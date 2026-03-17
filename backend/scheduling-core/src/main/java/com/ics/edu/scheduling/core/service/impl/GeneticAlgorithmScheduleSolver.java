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
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GeneticAlgorithmScheduleSolver implements EnhancedScheduleSolverService {

    private static final String ALGORITHM_NAME = "遗传算法排课求解器";
    private static final String ALGORITHM_TYPE = "GENETIC_ALGORITHM";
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
        
        int populationSize = config.populationSize() > 0 ? config.populationSize() : 50;
        int maxIterations = config.maxIterations() > 0 ? config.maxIterations() : 1000;
        double mutationRate = config.mutationRate() > 0 ? config.mutationRate() : 0.1;
        double crossoverRate = config.crossoverRate() > 0 ? config.crossoverRate() : 0.8;
        
        List<Chromosome> population = initializePopulation(courses, timeslots, courseCandidateRooms, populationSize);
        
        Chromosome bestChromosome = null;
        double bestFitness = Double.MAX_VALUE;
        int noImprovementCount = 0;
        int iteration = 0;
        
        for (iteration = 0; iteration < maxIterations; iteration++) {
            for (Chromosome chromosome : population) {
                double fitness = calculateFitness(chromosome, courses, timeslots, courseCandidateRooms, preferences, weights);
                chromosome.setFitness(fitness);
            }
            
            population.sort(Comparator.comparingDouble(Chromosome::getFitness));
            
            if (population.get(0).getFitness() < bestFitness) {
                bestFitness = population.get(0).getFitness();
                bestChromosome = population.get(0).copy();
                noImprovementCount = 0;
            } else {
                noImprovementCount++;
            }
            
            if (noImprovementCount > maxIterations / 10) {
                break;
            }
            
            if (bestFitness == 0) {
                break;
            }
            
            List<Chromosome> newPopulation = new ArrayList<>();
            
            int eliteCount = Math.max(2, populationSize / 10);
            for (int i = 0; i < eliteCount && i < population.size(); i++) {
                newPopulation.add(population.get(i).copy());
            }
            
            while (newPopulation.size() < populationSize) {
                Chromosome parent1 = selectParent(population);
                Chromosome parent2 = selectParent(population);
                
                if (random.nextDouble() < crossoverRate) {
                    Chromosome[] children = crossover(parent1, parent2);
                    newPopulation.add(children[0]);
                    if (newPopulation.size() < populationSize) {
                        newPopulation.add(children[1]);
                    }
                } else {
                    newPopulation.add(parent1.copy());
                    if (newPopulation.size() < populationSize) {
                        newPopulation.add(parent2.copy());
                    }
                }
            }
            
            for (int i = eliteCount; i < newPopulation.size(); i++) {
                if (random.nextDouble() < mutationRate) {
                    mutate(newPopulation.get(i), timeslots, courseCandidateRooms);
                }
            }
            
            population = newPopulation;
        }
        
        if (bestChromosome == null) {
            throw new BusinessException(422, "遗传算法未能生成有效排课方案");
        }
        
        List<LessonAssignment> assignments = convertToAssignments(bestChromosome, courses, courseCandidateRooms, semesterId);
        
        long computationTime = System.currentTimeMillis() - startTime;
        
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("finalFitness", bestFitness);
        metrics.put("iterations", iteration);
        metrics.put("populationSize", populationSize);
        metrics.put("converged", bestFitness < 1.0);
        
        ScheduleQualityReport qualityReport = createQualityReport(
            semesterId, assignments, problem, preferences, computationTime, metrics, iteration, bestFitness < 1.0
        );
        
        return new EnhancedScheduleResult(semesterId, assignments, qualityReport, ALGORITHM_TYPE, iteration, bestFitness < 1.0);
    }
    
    @Override
    public int getRecommendedMaxIterations() {
        return 2000;
    }
    
    private List<Chromosome> initializePopulation(List<Course> courses, List<Timeslot> timeslots,
                                                   Map<Long, List<Room>> courseCandidateRooms, int populationSize) {
        List<Chromosome> population = new ArrayList<>();
        for (int i = 0; i < populationSize; i++) {
            Chromosome chromosome = new Chromosome();
            for (Course course : courses) {
                int weeklyHours = course.weeklyHours() != null ? course.weeklyHours() : 1;
                List<Room> candidateRooms = courseCandidateRooms.get(course.id());
                if (candidateRooms == null || candidateRooms.isEmpty()) {
                    throw new BusinessException(422, "课程无可用教室: " + course.id());
                }
                for (int h = 0; h < weeklyHours; h++) {
                    Timeslot slot = timeslots.get(random.nextInt(timeslots.size()));
                    Room room = candidateRooms.get(random.nextInt(candidateRooms.size()));
                    chromosome.addGene(new Gene(course.id(), slot.dayOfWeek(), slot.period(), room.id()));
                }
            }
            population.add(chromosome);
        }
        return population;
    }
    
    private double calculateFitness(Chromosome chromosome, List<Course> courses, List<Timeslot> timeslots,
                                    Map<Long, List<Room>> courseCandidateRooms, List<TeacherPreference> preferences,
                                    ConstraintWeights weights) {
        double fitness = 0.0;
        
        List<Gene> genes = chromosome.getGenes();
        Map<Long, List<Gene>> courseGenes = genes.stream()
            .collect(Collectors.groupingBy(Gene::getCourseId));
        
        Set<String> roomSlots = new HashSet<>();
        Set<String> teacherSlots = new HashSet<>();
        Set<String> classSlots = new HashSet<>();
        
        Map<Long, Course> courseMap = courses.stream()
            .collect(Collectors.toMap(Course::id, c -> c));
        
        Map<Long, TeacherPreference> prefMap = preferences.stream()
            .collect(Collectors.toMap(TeacherPreference::teacherId, p -> p));
        
        for (Gene gene : genes) {
            Course course = courseMap.get(gene.getCourseId());
            if (course == null) continue;
            
            String roomKey = gene.getRoomId() + "-" + gene.getDayOfWeek() + "-" + gene.getPeriod();
            String teacherKey = course.teacherId() + "-" + gene.getDayOfWeek() + "-" + gene.getPeriod();
            String classKey = course.classGroupId() + "-" + gene.getDayOfWeek() + "-" + gene.getPeriod();
            
            if (roomSlots.contains(roomKey)) {
                fitness += weights.roomConflictWeight();
            }
            if (teacherSlots.contains(teacherKey)) {
                fitness += weights.teacherConflictWeight();
            }
            if (classSlots.contains(classKey)) {
                fitness += weights.classConflictWeight();
            }
            
            roomSlots.add(roomKey);
            teacherSlots.add(teacherKey);
            classSlots.add(classKey);
            
            TeacherPreference pref = prefMap.get(course.teacherId());
            if (pref != null) {
                if (pref.isUnavailable(gene.getDayOfWeek(), gene.getPeriod())) {
                    fitness += weights.teacherPreferenceWeight() * 2;
                } else if (!pref.isPreferred(gene.getDayOfWeek(), gene.getPeriod())) {
                    fitness += weights.teacherPreferenceWeight() * 0.5;
                }
            }
        }
        
        for (Map.Entry<Long, List<Gene>> entry : courseGenes.entrySet()) {
            List<Gene> courseGeneList = entry.getValue();
            Set<Integer> days = courseGeneList.stream()
                .map(Gene::getDayOfWeek)
                .collect(Collectors.toSet());
            
            if (courseGeneList.size() > 1 && days.size() < courseGeneList.size()) {
                fitness += weights.sameDayPenaltyWeight() * (courseGeneList.size() - days.size());
            }
        }
        
        return fitness;
    }
    
    private Chromosome selectParent(List<Chromosome> population) {
        int tournamentSize = 5;
        Chromosome best = null;
        for (int i = 0; i < tournamentSize; i++) {
            Chromosome candidate = population.get(random.nextInt(population.size()));
            if (best == null || candidate.getFitness() < best.getFitness()) {
                best = candidate;
            }
        }
        return best;
    }
    
    private Chromosome[] crossover(Chromosome parent1, Chromosome parent2) {
        List<Gene> genes1 = parent1.getGenes();
        List<Gene> genes2 = parent2.getGenes();
        
        int crossoverPoint = random.nextInt(genes1.size());
        
        Chromosome child1 = new Chromosome();
        Chromosome child2 = new Chromosome();
        
        for (int i = 0; i < genes1.size(); i++) {
            if (i < crossoverPoint) {
                child1.addGene(genes1.get(i));
                child2.addGene(genes2.get(i));
            } else {
                child1.addGene(genes2.get(i));
                child2.addGene(genes1.get(i));
            }
        }
        
        return new Chromosome[]{child1, child2};
    }
    
    private void mutate(Chromosome chromosome, List<Timeslot> timeslots, Map<Long, List<Room>> courseCandidateRooms) {
        List<Gene> genes = chromosome.getGenes();
        int mutationIndex = random.nextInt(genes.size());
        Gene gene = genes.get(mutationIndex);
        
        List<Room> candidateRooms = courseCandidateRooms.get(gene.getCourseId());
        if (candidateRooms != null && !candidateRooms.isEmpty()) {
            Timeslot newSlot = timeslots.get(random.nextInt(timeslots.size()));
            Room newRoom = candidateRooms.get(random.nextInt(candidateRooms.size()));
            genes.set(mutationIndex, new Gene(gene.getCourseId(), newSlot.dayOfWeek(), newSlot.period(), newRoom.id()));
        }
    }
    
    private List<LessonAssignment> convertToAssignments(Chromosome chromosome, List<Course> courses,
                                                         Map<Long, List<Room>> courseCandidateRooms, String semesterId) {
        List<LessonAssignment> assignments = new ArrayList<>();
        Map<Long, Course> courseMap = courses.stream()
            .collect(Collectors.toMap(Course::id, c -> c));
        
        long assignmentId = 1L;
        for (Gene gene : chromosome.getGenes()) {
            Course course = courseMap.get(gene.getCourseId());
            if (course == null) continue;
            
            Room room = findRoomById(courseCandidateRooms.get(gene.getCourseId()), gene.getRoomId());
            String roomCode = room != null ? room.code() : "UNKNOWN";
            
            assignments.add(new LessonAssignment(
                assignmentId++,
                course.id(),
                course.name(),
                course.teacherId(),
                course.classGroupId(),
                gene.getRoomId(),
                roomCode,
                gene.getDayOfWeek(),
                gene.getPeriod(),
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
    
    private static class Chromosome {
        private final List<Gene> genes = new ArrayList<>();
        private double fitness = Double.MAX_VALUE;
        
        public void addGene(Gene gene) {
            genes.add(gene);
        }
        
        public List<Gene> getGenes() {
            return genes;
        }
        
        public double getFitness() {
            return fitness;
        }
        
        public void setFitness(double fitness) {
            this.fitness = fitness;
        }
        
        public Chromosome copy() {
            Chromosome copy = new Chromosome();
            copy.genes.addAll(this.genes);
            copy.fitness = this.fitness;
            return copy;
        }
    }
    
    private static class Gene {
        private final Long courseId;
        private final int dayOfWeek;
        private final int period;
        private final Long roomId;
        
        public Gene(Long courseId, int dayOfWeek, int period, Long roomId) {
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
