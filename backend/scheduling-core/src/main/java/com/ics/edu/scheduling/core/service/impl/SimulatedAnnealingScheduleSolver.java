package com.ics.edu.scheduling.core.service.impl;

import com.ics.edu.scheduling.common.exception.BusinessException;
import com.ics.edu.scheduling.core.domain.Course;
import com.ics.edu.scheduling.core.domain.LessonAssignment;
import com.ics.edu.scheduling.core.domain.Room;
import com.ics.edu.scheduling.core.domain.Timeslot;
import com.ics.edu.scheduling.core.model.ConstraintWeights;
import com.ics.edu.scheduling.core.model.EnhancedScheduleResult;
import com.ics.edu.scheduling.core.model.SchedulingConfig;
import com.ics.edu.scheduling.core.model.ScheduleProblem;
import com.ics.edu.scheduling.core.model.ScheduleQualityReport;
import com.ics.edu.scheduling.core.model.TeacherPreference;
import com.ics.edu.scheduling.core.service.EnhancedScheduleSolverService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SimulatedAnnealingScheduleSolver implements EnhancedScheduleSolverService {

    private static final String ALGORITHM_NAME = "模拟退火算法排课求解器";
    private static final String ALGORITHM_TYPE = "SIMULATED_ANNEALING";
    private final Random random = new Random(42);

    @Override
    public String getAlgorithmName() {
        return ALGORITHM_NAME;
    }

    @Override
    public String getAlgorithmType() {
        return ALGORITHM_TYPE;
    }

    @Override
    public EnhancedScheduleResult solve(String semesterId, ScheduleProblem problem, SchedulingConfig config) {
        long startTime = System.currentTimeMillis();
        
        List<Course> courses = problem.courses();
        List<Room> rooms = problem.rooms();
        List<Timeslot> timeslots = problem.timeslots();
        List<TeacherPreference> preferences = config.teacherPreferences();
        ConstraintWeights weights = config.constraintWeights();
        
        Map<Long, List<Room>> courseCandidateRooms = new HashMap<>();
        for (Course course : courses) {
            courseCandidateRooms.put(course.id(), filterCandidateRooms(course, rooms));
        }
        
        int maxIterations = config.maxIterations() > 0 ? config.maxIterations() : 50000;
        double initialTemp = config.initialTemperature() > 0 ? config.initialTemperature() : 10000.0;
        double coolingRate = config.coolingRate() > 0 ? config.coolingRate() : 0.9995;
        
        Solution currentSolution = generateInitialSolution(courses, timeslots, courseCandidateRooms);
        double currentEnergy = calculateEnergy(currentSolution, courses, timeslots, courseCandidateRooms, preferences, weights);
        
        Solution bestSolution = currentSolution.copy();
        double bestEnergy = currentEnergy;
        
        double temperature = initialTemp;
        int iteration = 0;
        int noImprovementCount = 0;
        final int maxNoImprovement = maxIterations / 20;
        
        for (iteration = 0; iteration < maxIterations; iteration++) {
            Solution neighborSolution = generateNeighbor(currentSolution, timeslots, courseCandidateRooms);
            double neighborEnergy = calculateEnergy(neighborSolution, courses, timeslots, courseCandidateRooms, preferences, weights);
            
            double delta = neighborEnergy - currentEnergy;
            
            if (delta < 0 || random.nextDouble() < Math.exp(-delta / temperature)) {
                currentSolution = neighborSolution;
                currentEnergy = neighborEnergy;
                
                if (currentEnergy < bestEnergy) {
                    bestSolution = currentSolution.copy();
                    bestEnergy = currentEnergy;
                    noImprovementCount = 0;
                } else {
                    noImprovementCount++;
                }
            } else {
                noImprovementCount++;
            }
            
            temperature *= coolingRate;
            
            if (noImprovementCount > maxNoImprovement) {
                break;
            }
            
            if (bestEnergy == 0) {
                break;
            }
            
            if (temperature < 0.001) {
                break;
            }
        }
        
        List<LessonAssignment> assignments = convertToAssignments(bestSolution, courses, courseCandidateRooms, semesterId);
        
        long computationTime = System.currentTimeMillis() - startTime;
        
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("finalEnergy", bestEnergy);
        metrics.put("iterations", iteration);
        metrics.put("finalTemperature", temperature);
        metrics.put("initialTemperature", initialTemp);
        metrics.put("converged", bestEnergy < 1.0);
        
        ScheduleQualityReport qualityReport = createQualityReport(
            semesterId, assignments, problem, preferences, computationTime, metrics, iteration, bestEnergy < 1.0
        );
        
        return new EnhancedScheduleResult(semesterId, assignments, qualityReport, ALGORITHM_TYPE, iteration, bestEnergy < 1.0);
    }
    
    @Override
    public int getRecommendedMaxIterations() {
        return 50000;
    }
    
    private Solution generateInitialSolution(List<Course> courses, List<Timeslot> timeslots,
                                              Map<Long, List<Room>> courseCandidateRooms) {
        Solution solution = new Solution();
        
        for (Course course : courses) {
            int weeklyHours = course.weeklyHours() != null ? course.weeklyHours() : 1;
            List<Room> candidateRooms = courseCandidateRooms.get(course.id());
            if (candidateRooms == null || candidateRooms.isEmpty()) {
                throw new BusinessException(422, "课程无可用教室: " + course.id());
            }
            
            for (int h = 0; h < weeklyHours; h++) {
                Timeslot slot = timeslots.get(random.nextInt(timeslots.size()));
                Room room = candidateRooms.get(random.nextInt(candidateRooms.size()));
                solution.addSlot(new Slot(course.id(), slot.dayOfWeek(), slot.period(), room.id()));
            }
        }
        
        return solution;
    }
    
    private Solution generateNeighbor(Solution current, List<Timeslot> timeslots,
                                       Map<Long, List<Room>> courseCandidateRooms) {
        Solution neighbor = current.copy();
        List<Slot> slots = neighbor.getSlots();
        
        if (slots.isEmpty()) return neighbor;
        
        int mutationType = random.nextInt(3);
        
        switch (mutationType) {
            case 0:
                int idx = random.nextInt(slots.size());
                Slot oldSlot = slots.get(idx);
                Timeslot newTimeslot = timeslots.get(random.nextInt(timeslots.size()));
                slots.set(idx, new Slot(oldSlot.getCourseId(), newTimeslot.dayOfWeek(), 
                                        newTimeslot.period(), oldSlot.getRoomId()));
                break;
                
            case 1:
                int idx2 = random.nextInt(slots.size());
                Slot oldSlot2 = slots.get(idx2);
                List<Room> rooms = courseCandidateRooms.get(oldSlot2.getCourseId());
                if (rooms != null && rooms.size() > 1) {
                    Room newRoom = rooms.get(random.nextInt(rooms.size()));
                    slots.set(idx2, new Slot(oldSlot2.getCourseId(), oldSlot2.getDayOfWeek(), 
                                            oldSlot2.getPeriod(), newRoom.id()));
                }
                break;
                
            case 2:
                if (slots.size() >= 2) {
                    int idx1 = random.nextInt(slots.size());
                    int idx2swap = random.nextInt(slots.size());
                    while (idx2swap == idx1) {
                        idx2swap = random.nextInt(slots.size());
                    }
                    Slot temp = slots.get(idx1);
                    slots.set(idx1, slots.get(idx2swap));
                    slots.set(idx2swap, temp);
                }
                break;
        }
        
        return neighbor;
    }
    
    private double calculateEnergy(Solution solution, List<Course> courses, List<Timeslot> timeslots,
                                    Map<Long, List<Room>> courseCandidateRooms, List<TeacherPreference> preferences,
                                    ConstraintWeights weights) {
        double energy = 0.0;
        
        List<Slot> slots = solution.getSlots();
        Map<Long, List<Slot>> courseSlots = slots.stream()
            .collect(Collectors.groupingBy(Slot::getCourseId));
        
        Set<String> roomSlots = new HashSet<>();
        Set<String> teacherSlots = new HashSet<>();
        Set<String> classSlots = new HashSet<>();
        
        Map<Long, Course> courseMap = courses.stream()
            .collect(Collectors.toMap(Course::id, c -> c));
        
        Map<Long, TeacherPreference> prefMap = preferences.stream()
            .collect(Collectors.toMap(TeacherPreference::teacherId, p -> p));
        
        for (Slot slot : slots) {
            Course course = courseMap.get(slot.getCourseId());
            if (course == null) continue;
            
            String roomKey = slot.getRoomId() + "-" + slot.getDayOfWeek() + "-" + slot.getPeriod();
            String teacherKey = course.teacherId() + "-" + slot.getDayOfWeek() + "-" + slot.getPeriod();
            String classKey = course.classGroupId() + "-" + slot.getDayOfWeek() + "-" + slot.getPeriod();
            
            if (roomSlots.contains(roomKey)) {
                energy += weights.roomConflictWeight();
            }
            if (teacherSlots.contains(teacherKey)) {
                energy += weights.teacherConflictWeight();
            }
            if (classSlots.contains(classKey)) {
                energy += weights.classConflictWeight();
            }
            
            roomSlots.add(roomKey);
            teacherSlots.add(teacherKey);
            classSlots.add(classKey);
            
            TeacherPreference pref = prefMap.get(course.teacherId());
            if (pref != null) {
                if (pref.isUnavailable(slot.getDayOfWeek(), slot.getPeriod())) {
                    energy += weights.teacherPreferenceWeight() * 2;
                } else if (!pref.isPreferred(slot.getDayOfWeek(), slot.getPeriod())) {
                    energy += weights.teacherPreferenceWeight() * 0.3;
                }
            }
        }
        
        for (Map.Entry<Long, List<Slot>> entry : courseSlots.entrySet()) {
            List<Slot> courseSlotList = entry.getValue();
            Set<Integer> days = courseSlotList.stream()
                .map(Slot::getDayOfWeek)
                .collect(Collectors.toSet());
            
            if (courseSlotList.size() > 1 && days.size() < courseSlotList.size()) {
                energy += weights.sameDayPenaltyWeight() * (courseSlotList.size() - days.size());
            }
            
            courseSlotList.sort((a, b) -> {
                if (a.getDayOfWeek() != b.getDayOfWeek()) {
                    return a.getDayOfWeek() - b.getDayOfWeek();
                }
                return a.getPeriod() - b.getPeriod();
            });
            
            for (int i = 1; i < courseSlotList.size(); i++) {
                Slot prev = courseSlotList.get(i - 1);
                Slot curr = courseSlotList.get(i);
                if (prev.getDayOfWeek() == curr.getDayOfWeek() && 
                    Math.abs(prev.getPeriod() - curr.getPeriod()) == 1) {
                    energy -= weights.consecutivePeriodsWeight();
                }
            }
        }
        
        return energy;
    }
    
    private List<LessonAssignment> convertToAssignments(Solution solution, List<Course> courses,
                                                         Map<Long, List<Room>> courseCandidateRooms, String semesterId) {
        List<LessonAssignment> assignments = new ArrayList<>();
        Map<Long, Course> courseMap = courses.stream()
            .collect(Collectors.toMap(Course::id, c -> c));
        
        long assignmentId = 1L;
        for (Slot slot : solution.getSlots()) {
            Course course = courseMap.get(slot.getCourseId());
            if (course == null) continue;
            
            Room room = findRoomById(courseCandidateRooms.get(slot.getCourseId()), slot.getRoomId());
            String roomCode = room != null ? room.code() : "UNKNOWN";
            
            assignments.add(new LessonAssignment(
                assignmentId++,
                course.id(),
                course.name(),
                course.teacherId(),
                course.classGroupId(),
                slot.getRoomId(),
                roomCode,
                slot.getDayOfWeek(),
                slot.getPeriod(),
                semesterId
            ));
        }
        
        return assignments;
    }
    
    private Room findRoomById(List<Room> rooms, Long roomId) {
        if (rooms == null) return null;
        return rooms.stream()
            .filter(r -> r.id().equals(roomId))
            .findFirst()
            .orElse(null);
    }
    
    private List<Room> filterCandidateRooms(Course course, List<Room> rooms) {
        return rooms.stream()
            .filter(room -> {
                if (course.studentCount() != null && room.capacity() != null && room.capacity() < course.studentCount()) {
                    return false;
                }
                if (Boolean.TRUE.equals(course.requireMultimedia()) && !Boolean.TRUE.equals(room.multimedia())) {
                    return false;
                }
                return true;
            })
            .collect(Collectors.toList());
    }
    
    private ScheduleQualityReport createQualityReport(String semesterId, List<LessonAssignment> assignments,
                                                       ScheduleProblem problem, List<TeacherPreference> preferences,
                                                       long computationTimeMs, Map<String, Object> metrics,
                                                       int iterations, boolean converged) {
        int totalAssignments = assignments.size();
        int hardConflicts = countHardConflicts(assignments);
        int softConflicts = countSoftConflicts(assignments, preferences);
        
        double complianceRate = totalAssignments > 0 ? 
            (double)(totalAssignments - hardConflicts) / totalAssignments : 1.0;
        double teacherSatisfaction = calculateTeacherSatisfaction(assignments, preferences);
        double distributionBalance = calculateDistributionBalance(assignments);
        double roomUtilization = calculateRoomUtilization(assignments, problem);
        
        double overallScore = calculateOverallScore(complianceRate, teacherSatisfaction, 
                                                      distributionBalance, roomUtilization, hardConflicts);
        
        int estimatedAdjustments = (int)(hardConflicts * 1.5 + softConflicts * 0.3);
        
        Map<String, Double> detailedScores = new HashMap<>();
        detailedScores.put("compliance", complianceRate * 100);
        detailedScores.put("teacherSatisfaction", teacherSatisfaction * 20);
        detailedScores.put("distributionBalance", distributionBalance * 100);
        detailedScores.put("roomUtilization", roomUtilization * 100);
        
        return new ScheduleQualityReport(
            semesterId, ALGORITHM_TYPE, computationTimeMs, overallScore,
            complianceRate, teacherSatisfaction, distributionBalance, roomUtilization,
            totalAssignments, hardConflicts, softConflicts, estimatedAdjustments,
            detailedScores, Collections.emptyList(), metrics
        );
    }
    
    private int countHardConflicts(List<LessonAssignment> assignments) {
        int conflicts = 0;
        Set<String> roomSlots = new HashSet<>();
        Set<String> teacherSlots = new HashSet<>();
        Set<String> classSlots = new HashSet<>();
        
        for (LessonAssignment a : assignments) {
            String roomKey = a.roomId() + "-" + a.dayOfWeek() + "-" + a.period();
            String teacherKey = a.teacherId() + "-" + a.dayOfWeek() + "-" + a.period();
            String classKey = a.classGroupId() + "-" + a.dayOfWeek() + "-" + a.period();
            
            if (roomSlots.contains(roomKey)) conflicts++;
            if (teacherSlots.contains(teacherKey)) conflicts++;
            if (classSlots.contains(classKey)) conflicts++;
            
            roomSlots.add(roomKey);
            teacherSlots.add(teacherKey);
            classSlots.add(classKey);
        }
        
        return conflicts;
    }
    
    private int countSoftConflicts(List<LessonAssignment> assignments, List<TeacherPreference> preferences) {
        Map<Long, TeacherPreference> prefMap = preferences.stream()
            .collect(Collectors.toMap(TeacherPreference::teacherId, p -> p));
        
        int conflicts = 0;
        for (LessonAssignment a : assignments) {
            TeacherPreference pref = prefMap.get(a.teacherId());
            if (pref != null && pref.isUnavailable(a.dayOfWeek(), a.period())) {
                conflicts++;
            }
        }
        
        return conflicts;
    }
    
    private double calculateTeacherSatisfaction(List<LessonAssignment> assignments, List<TeacherPreference> preferences) {
        if (preferences.isEmpty()) return 1.0;
        
        Map<Long, TeacherPreference> prefMap = preferences.stream()
            .collect(Collectors.toMap(TeacherPreference::teacherId, p -> p));
        
        double totalSatisfaction = 0.0;
        int count = 0;
        
        for (LessonAssignment a : assignments) {
            TeacherPreference pref = prefMap.get(a.teacherId());
            if (pref != null) {
                totalSatisfaction += pref.calculateSatisfaction(a.dayOfWeek(), a.period(), a.roomId());
                count++;
            }
        }
        
        return count > 0 ? (totalSatisfaction / count + 1) / 2 : 1.0;
    }
    
    private double calculateDistributionBalance(List<LessonAssignment> assignments) {
        Map<Integer, Long> dayDistribution = assignments.stream()
            .collect(Collectors.groupingBy(LessonAssignment::dayOfWeek, Collectors.counting()));
        
        if (dayDistribution.isEmpty()) return 1.0;
        
        double mean = assignments.size() / 5.0;
        double variance = dayDistribution.values().stream()
            .mapToDouble(count -> Math.pow(count - mean, 2))
            .sum() / 5.0;
        
        double stdDev = Math.sqrt(variance);
        return Math.max(0, 1 - stdDev / mean);
    }
    
    private double calculateRoomUtilization(List<LessonAssignment> assignments, ScheduleProblem problem) {
        if (problem.rooms().isEmpty()) return 1.0;
        
        Set<Long> usedRooms = assignments.stream()
            .map(LessonAssignment::roomId)
            .collect(Collectors.toSet());
        
        return (double) usedRooms.size() / problem.rooms().size();
    }
    
    private double calculateOverallScore(double compliance, double satisfaction, 
                                          double balance, double utilization, int hardConflicts) {
        double score = 0.0;
        
        score += compliance * 40;
        score += satisfaction * 25;
        score += balance * 20;
        score += utilization * 15;
        
        score -= hardConflicts * 5;
        
        return Math.max(0, Math.min(100, score));
    }
    
    private static class Solution {
        private final List<Slot> slots = new ArrayList<>();
        
        public void addSlot(Slot slot) {
            slots.add(slot);
        }
        
        public List<Slot> getSlots() {
            return slots;
        }
        
        public Solution copy() {
            Solution copy = new Solution();
            copy.slots.addAll(this.slots);
            return copy;
        }
    }
    
    private static class Slot {
        private final Long courseId;
        private final int dayOfWeek;
        private final int period;
        private final Long roomId;
        
        public Slot(Long courseId, int dayOfWeek, int period, Long roomId) {
            this.courseId = courseId;
            this.dayOfWeek = dayOfWeek;
            this.period = period;
            this.roomId = roomId;
        }
        
        public Long getCourseId() { return courseId; }
        public int getDayOfWeek() { return dayOfWeek; }
        public int getPeriod() { return period; }
        public Long getRoomId() { return roomId; }
    }
}
