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
import com.ics.edu.scheduling.core.model.ScheduleResult;
import com.ics.edu.scheduling.core.model.TeacherPreference;
import com.ics.edu.scheduling.core.service.EnhancedScheduleSolverService;
import com.ics.edu.scheduling.core.service.ScheduleSolverService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class SimpleGreedyScheduleSolverService implements ScheduleSolverService, EnhancedScheduleSolverService {

    private static final String ALGORITHM_NAME = "贪心算法排课求解器";
    private static final String ALGORITHM_TYPE = "GREEDY";

    @Override
    public String getAlgorithmName() {
        return ALGORITHM_NAME;
    }

    @Override
    public String getAlgorithmType() {
        return ALGORITHM_TYPE;
    }

    @Override
    public ScheduleResult solve(String semesterId, ScheduleProblem problem) {
        return solve(semesterId, problem, SchedulingConfig.defaultConfig()).toBasicResult();
    }
    
    @Override
    public EnhancedScheduleResult solve(String semesterId, ScheduleProblem problem, SchedulingConfig config) {
        long startTime = System.currentTimeMillis();
        
        List<Course> sortedCourses = new ArrayList<>(problem.courses());
        sortedCourses.sort(Comparator
                .comparing((Course course) -> estimatedCandidateRoomCount(course, problem.rooms()))
                .thenComparing(Course::studentCount, Comparator.reverseOrder()));

        List<LessonAssignment> assignments = new ArrayList<>();
        Set<String> roomBusy = new HashSet<>();
        Set<String> teacherBusy = new HashSet<>();
        Set<String> classBusy = new HashSet<>();
        Map<Long, Set<Integer>> courseDays = new HashMap<>();

        int softPenalty = 0;
        long assignmentSeq = 1L;

        Map<Long, List<Room>> courseCandidateRooms = new HashMap<>();
        for (Course course : sortedCourses) {
            courseCandidateRooms.put(course.id(), filterCandidateRooms(course, problem.rooms()));
        }

        for (Course course : sortedCourses) {
            int weeklyHours = course.weeklyHours() == null ? 1 : course.weeklyHours();
            List<Room> candidateRooms = courseCandidateRooms.get(course.id());
            if (candidateRooms == null || candidateRooms.isEmpty()) {
                throw new BusinessException(422, "无法生成可行课表：课程无可用教室，课程ID=" + course.id());
            }
            for (int i = 0; i < weeklyHours; i++) {
                SlotChoice choice = findFeasibleSlot(course, problem.timeslots(), candidateRooms, roomBusy, teacherBusy, classBusy, courseDays, config);
                LessonAssignment assignment = choice.assignment();
                assignment = new LessonAssignment(
                        assignmentSeq++,
                        assignment.courseId(),
                        assignment.courseName(),
                        assignment.teacherId(),
                        assignment.classGroupId(),
                        assignment.roomId(),
                        assignment.roomCode(),
                        assignment.dayOfWeek(),
                        assignment.period(),
                        semesterId);
                assignments.add(assignment);
                roomBusy.add(roomSlotKey(assignment.roomId(), assignment.dayOfWeek(), assignment.period()));
                teacherBusy.add(teacherSlotKey(assignment.teacherId(), assignment.dayOfWeek(), assignment.period()));
                classBusy.add(classSlotKey(assignment.classGroupId(), assignment.dayOfWeek(), assignment.period()));
                courseDays.computeIfAbsent(course.id(), unused -> new HashSet<>()).add(assignment.dayOfWeek());
                softPenalty += choice.softPenalty();
            }
        }

        long computationTime = System.currentTimeMillis() - startTime;
        
        ScheduleQualityReport qualityReport = createQualityReport(
            semesterId, assignments, problem, config.teacherPreferences(), 
            computationTime, softPenalty
        );
        
        return new EnhancedScheduleResult(
            semesterId, assignments, qualityReport, ALGORITHM_TYPE, 1, true
        );
    }
    
    @Override
    public boolean supportsMultiObjective() {
        return false;
    }
    
    @Override
    public int getRecommendedMaxIterations() {
        return 1;
    }

    private SlotChoice findFeasibleSlot(Course course,
                                        List<Timeslot> timeslots,
                                        List<Room> candidateRooms,
                                        Set<String> roomBusy,
                                        Set<String> teacherBusy,
                                        Set<String> classBusy,
                                        Map<Long, Set<Integer>> courseDays,
                                        SchedulingConfig config) {
        LessonAssignment best = null;
        int bestPenalty = Integer.MAX_VALUE;
        
        Map<Long, TeacherPreference> prefMap = new HashMap<>();
        if (config.teacherPreferences() != null) {
            for (TeacherPreference pref : config.teacherPreferences()) {
                prefMap.put(pref.teacherId(), pref);
            }
        }

        for (Timeslot timeslot : timeslots) {
            for (Room room : candidateRooms) {

                String roomKey = roomSlotKey(room.id(), timeslot.dayOfWeek(), timeslot.period());
                String teacherKey = teacherSlotKey(course.teacherId(), timeslot.dayOfWeek(), timeslot.period());
                String classKey = classSlotKey(course.classGroupId(), timeslot.dayOfWeek(), timeslot.period());

                if (!roomBusy.contains(roomKey) && !teacherBusy.contains(teacherKey) && !classBusy.contains(classKey)) {
                    int penalty = estimateSoftPenalty(course, timeslot, teacherBusy, courseDays, prefMap);
                    LessonAssignment candidate = new LessonAssignment(
                            null,
                            course.id(),
                            course.name(),
                            course.teacherId(),
                            course.classGroupId(),
                            room.id(),
                            room.code(),
                            timeslot.dayOfWeek(),
                            timeslot.period());

                    if (penalty < bestPenalty) {
                        bestPenalty = penalty;
                        best = candidate;
                    }
                }
            }
        }

        if (best != null) {
            return new SlotChoice(best, bestPenalty);
        }

        throw new BusinessException(422, "无法生成可行课表：资源不足或约束冲突过多，课程ID=" + course.id());
    }

    private int estimateSoftPenalty(Course course,
                                    Timeslot timeslot,
                                    Set<String> teacherBusy,
                                    Map<Long, Set<Integer>> courseDays,
                                    Map<Long, TeacherPreference> prefMap) {
        int penalty = 0;
        Set<Integer> usedDays = courseDays.get(course.id());
        if (usedDays != null && usedDays.contains(timeslot.dayOfWeek())) {
            penalty += 3;
        }

        String teacherPrev = teacherSlotKey(course.teacherId(), timeslot.dayOfWeek(), timeslot.period() - 1);
        String teacherNext = teacherSlotKey(course.teacherId(), timeslot.dayOfWeek(), timeslot.period() + 1);
        if (teacherBusy.contains(teacherPrev) || teacherBusy.contains(teacherNext)) {
            penalty += 1;
        }
        
        TeacherPreference pref = prefMap.get(course.teacherId());
        if (pref != null) {
            if (pref.isUnavailable(timeslot.dayOfWeek(), timeslot.period())) {
                penalty += 10;
            } else if (!pref.isPreferred(timeslot.dayOfWeek(), timeslot.period())) {
                penalty += 2;
            }
        }
        
        return penalty;
    }

    private int estimatedCandidateRoomCount(Course course, List<Room> rooms) {
        return filterCandidateRooms(course, rooms).size();
    }

    private List<Room> filterCandidateRooms(Course course, List<Room> rooms) {
        List<Room> result = new ArrayList<>();
        for (Room room : rooms) {
            if (course.studentCount() != null && room.capacity() != null && room.capacity() < course.studentCount()) {
                continue;
            }
            if (Boolean.TRUE.equals(course.requireMultimedia()) && !Boolean.TRUE.equals(room.multimedia())) {
                continue;
            }
            result.add(room);
        }
        return result;
    }

    private String roomSlotKey(Long roomId, Integer day, Integer period) {
        return roomId + "-" + day + "-" + period;
    }

    private String teacherSlotKey(Long teacherId, Integer day, Integer period) {
        return teacherId + "-" + day + "-" + period;
    }

    private String classSlotKey(Long classId, Integer day, Integer period) {
        return classId + "-" + day + "-" + period;
    }
    
    private ScheduleQualityReport createQualityReport(String semesterId, List<LessonAssignment> assignments,
                                                       ScheduleProblem problem, List<TeacherPreference> preferences,
                                                       long computationTimeMs, int softPenalty) {
        int totalAssignments = assignments.size();
        int hardConflicts = countHardConflicts(assignments);
        
        double complianceRate = totalAssignments > 0 ? 
            (double)(totalAssignments - hardConflicts) / totalAssignments : 1.0;
        double teacherSatisfaction = calculateTeacherSatisfaction(assignments, preferences);
        double distributionBalance = calculateDistributionBalance(assignments);
        double roomUtilization = calculateRoomUtilization(assignments, problem);
        
        double overallScore = calculateOverallScore(complianceRate, teacherSatisfaction, 
                                                      distributionBalance, roomUtilization, hardConflicts);
        
        int estimatedAdjustments = (int)(hardConflicts * 1.5 + softPenalty * 0.1);
        
        Map<String, Double> detailedScores = new HashMap<>();
        detailedScores.put("compliance", complianceRate * 100);
        detailedScores.put("teacherSatisfaction", teacherSatisfaction * 20);
        detailedScores.put("distributionBalance", distributionBalance * 100);
        detailedScores.put("roomUtilization", roomUtilization * 100);
        
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("softPenalty", softPenalty);
        
        return new ScheduleQualityReport(
            semesterId, ALGORITHM_TYPE, computationTimeMs, overallScore,
            complianceRate, teacherSatisfaction, distributionBalance, roomUtilization,
            totalAssignments, hardConflicts, softPenalty, estimatedAdjustments,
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
    
    private double calculateTeacherSatisfaction(List<LessonAssignment> assignments, List<TeacherPreference> preferences) {
        if (preferences == null || preferences.isEmpty()) return 1.0;
        
        Map<Long, TeacherPreference> prefMap = new HashMap<>();
        for (TeacherPreference pref : preferences) {
            prefMap.put(pref.teacherId(), pref);
        }
        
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
        Map<Integer, Long> dayDistribution = new HashMap<>();
        for (LessonAssignment a : assignments) {
            dayDistribution.merge(a.dayOfWeek(), 1L, Long::sum);
        }
        
        if (dayDistribution.isEmpty()) return 1.0;
        
        double mean = assignments.size() / 5.0;
        double variance = 0;
        for (int day = 1; day <= 5; day++) {
            long count = dayDistribution.getOrDefault(day, 0L);
            variance += Math.pow(count - mean, 2);
        }
        variance /= 5.0;
        
        double stdDev = Math.sqrt(variance);
        return mean > 0 ? Math.max(0, 1 - stdDev / mean) : 1.0;
    }
    
    private double calculateRoomUtilization(List<LessonAssignment> assignments, ScheduleProblem problem) {
        if (problem.rooms().isEmpty()) return 1.0;
        
        Set<Long> usedRooms = new HashSet<>();
        for (LessonAssignment a : assignments) {
            usedRooms.add(a.roomId());
        }
        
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

    private record SlotChoice(LessonAssignment assignment, int softPenalty) {
    }
}
