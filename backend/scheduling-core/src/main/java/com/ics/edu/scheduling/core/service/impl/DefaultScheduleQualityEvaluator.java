package com.ics.edu.scheduling.core.service.impl;

import com.ics.edu.scheduling.core.domain.ClassGroup;
import com.ics.edu.scheduling.core.domain.Course;
import com.ics.edu.scheduling.core.domain.LessonAssignment;
import com.ics.edu.scheduling.core.domain.Room;
import com.ics.edu.scheduling.core.domain.Teacher;
import com.ics.edu.scheduling.core.model.QualityIssue;
import com.ics.edu.scheduling.core.model.ScheduleProblem;
import com.ics.edu.scheduling.core.model.ScheduleQualityReport;
import com.ics.edu.scheduling.core.model.TeacherPreference;
import com.ics.edu.scheduling.core.service.ScheduleQualityEvaluator;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DefaultScheduleQualityEvaluator implements ScheduleQualityEvaluator {

    @Override
    public ScheduleQualityReport evaluate(String semesterId, String algorithmType,
                                           List<LessonAssignment> assignments, ScheduleProblem problem,
                                           List<TeacherPreference> preferences, long computationTimeMs,
                                           Map<String, Object> algorithmMetrics) {
        int totalAssignments = assignments.size();
        int hardConflicts = countHardConflicts(assignments);
        int softConflicts = countSoftConflicts(assignments, preferences);
        
        double complianceRate = calculateComplianceRate(assignments, problem);
        double teacherSatisfaction = calculateTeacherSatisfaction(assignments, preferences);
        double distributionBalance = calculateDistributionBalance(assignments);
        double roomUtilization = calculateRoomUtilization(assignments, problem);
        
        double overallScore = calculateOverallScore(complianceRate, teacherSatisfaction, 
                                                      distributionBalance, roomUtilization, hardConflicts);
        
        int estimatedAdjustments = estimateManualAdjustments(assignments, problem);
        
        List<QualityIssue> issues = identifyIssues(assignments, problem, preferences);
        
        Map<String, Double> detailedScores = new HashMap<>();
        detailedScores.put("compliance", complianceRate * 100);
        detailedScores.put("teacherSatisfaction", teacherSatisfaction * 20);
        detailedScores.put("distributionBalance", distributionBalance * 100);
        detailedScores.put("roomUtilization", roomUtilization * 100);
        detailedScores.put("hardConflicts", (double) hardConflicts);
        detailedScores.put("softConflicts", (double) softConflicts);
        
        Map<String, Object> metrics = algorithmMetrics != null ? algorithmMetrics : new HashMap<>();
        
        return new ScheduleQualityReport(
            semesterId, algorithmType, computationTimeMs, overallScore,
            complianceRate, teacherSatisfaction, distributionBalance, roomUtilization,
            totalAssignments, hardConflicts, softConflicts, estimatedAdjustments,
            detailedScores, issues, metrics
        );
    }
    
    @Override
    public double calculateOverallScore(List<LessonAssignment> assignments, ScheduleProblem problem,
                                         List<TeacherPreference> preferences) {
        double complianceRate = calculateComplianceRate(assignments, problem);
        double teacherSatisfaction = calculateTeacherSatisfaction(assignments, preferences);
        double distributionBalance = calculateDistributionBalance(assignments);
        double roomUtilization = calculateRoomUtilization(assignments, problem);
        int hardConflicts = countHardConflicts(assignments);
        
        return calculateOverallScore(complianceRate, teacherSatisfaction, 
                                      distributionBalance, roomUtilization, hardConflicts);
    }
    
    @Override
    public double calculateComplianceRate(List<LessonAssignment> assignments, ScheduleProblem problem) {
        if (assignments.isEmpty()) return 1.0;
        
        int totalAssignments = assignments.size();
        int hardConflicts = countHardConflicts(assignments);
        
        return (double)(totalAssignments - hardConflicts) / totalAssignments;
    }
    
    @Override
    public double calculateTeacherSatisfaction(List<LessonAssignment> assignments, 
                                                List<TeacherPreference> preferences) {
        if (preferences == null || preferences.isEmpty()) return 1.0;
        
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
        
        if (count == 0) return 1.0;
        
        double avgSatisfaction = totalSatisfaction / count;
        return (avgSatisfaction + 1) / 2;
    }
    
    @Override
    public double calculateDistributionBalance(List<LessonAssignment> assignments) {
        if (assignments.isEmpty()) return 1.0;
        
        Map<Integer, Long> dayDistribution = assignments.stream()
            .collect(Collectors.groupingBy(LessonAssignment::dayOfWeek, Collectors.counting()));
        
        double mean = assignments.size() / 5.0;
        
        if (mean == 0) return 1.0;
        
        double variance = 0;
        for (int day = 1; day <= 5; day++) {
            long count = dayDistribution.getOrDefault(day, 0L);
            variance += Math.pow(count - mean, 2);
        }
        variance /= 5.0;
        
        double stdDev = Math.sqrt(variance);
        double coefficientOfVariation = stdDev / mean;
        
        return Math.max(0, 1 - coefficientOfVariation);
    }
    
    @Override
    public double calculateRoomUtilization(List<LessonAssignment> assignments, ScheduleProblem problem) {
        if (problem.rooms().isEmpty()) return 1.0;
        
        Map<Long, Long> roomUsage = assignments.stream()
            .collect(Collectors.groupingBy(LessonAssignment::roomId, Collectors.counting()));
        
        int totalSlots = problem.timeslots().size();
        int totalRooms = problem.rooms().size();
        int maxPossibleUsage = totalSlots * totalRooms;
        
        if (maxPossibleUsage == 0) return 1.0;
        
        int usedSlots = roomUsage.values().stream().mapToInt(Long::intValue).sum();
        
        return (double) usedSlots / maxPossibleUsage;
    }
    
    @Override
    public int estimateManualAdjustments(List<LessonAssignment> assignments, ScheduleProblem problem) {
        int hardConflicts = countHardConflicts(assignments);
        int softConflicts = countSoftConflictsFromAssignments(assignments);
        
        int adjustments = (int)(hardConflicts * 2 + softConflicts * 0.5);
        
        Map<Long, List<LessonAssignment>> courseAssignments = assignments.stream()
            .collect(Collectors.groupingBy(LessonAssignment::courseId));
        
        for (List<LessonAssignment> courseList : courseAssignments.values()) {
            if (courseList.size() > 1) {
                Set<Integer> days = courseList.stream()
                    .map(LessonAssignment::dayOfWeek)
                    .collect(Collectors.toSet());
                if (days.size() == 1) {
                    adjustments += 1;
                }
            }
        }
        
        return adjustments;
    }
    
    @Override
    public List<QualityIssue> identifyIssues(List<LessonAssignment> assignments, 
                                              ScheduleProblem problem,
                                              List<TeacherPreference> preferences) {
        List<QualityIssue> issues = new ArrayList<>();
        
        Map<Long, Teacher> teacherMap = problem.teachers().stream()
            .collect(Collectors.toMap(Teacher::id, t -> t));
        Map<Long, ClassGroup> classMap = problem.classGroups().stream()
            .collect(Collectors.toMap(ClassGroup::id, c -> c));
        Map<Long, Room> roomMap = problem.rooms().stream()
            .collect(Collectors.toMap(Room::id, r -> r));
        Map<Long, Course> courseMap = problem.courses().stream()
            .collect(Collectors.toMap(Course::id, c -> c));
        
        Set<String> roomSlots = new HashSet<>();
        Set<String> teacherSlots = new HashSet<>();
        Set<String> classSlots = new HashSet<>();
        
        for (LessonAssignment a : assignments) {
            String roomKey = a.roomId() + "-" + a.dayOfWeek() + "-" + a.period();
            String teacherKey = a.teacherId() + "-" + a.dayOfWeek() + "-" + a.period();
            String classKey = a.classGroupId() + "-" + a.dayOfWeek() + "-" + a.period();
            
            if (roomSlots.contains(roomKey)) {
                Room room = roomMap.get(a.roomId());
                String roomName = room != null ? room.code() : "未知教室";
                issues.add(QualityIssue.critical(
                    "教室冲突: " + roomName + " 在周" + a.dayOfWeek() + "第" + a.period() + "节",
                    a.roomId(), "ROOM"
                ));
            }
            if (teacherSlots.contains(teacherKey)) {
                Teacher teacher = teacherMap.get(a.teacherId());
                String teacherName = teacher != null ? teacher.name() : "未知教师";
                issues.add(QualityIssue.critical(
                    "教师冲突: " + teacherName + " 在周" + a.dayOfWeek() + "第" + a.period() + "节",
                    a.teacherId(), "TEACHER"
                ));
            }
            if (classSlots.contains(classKey)) {
                ClassGroup classGroup = classMap.get(a.classGroupId());
                String className = classGroup != null ? classGroup.name() : "未知班级";
                issues.add(QualityIssue.critical(
                    "班级冲突: " + className + " 在周" + a.dayOfWeek() + "第" + a.period() + "节",
                    a.classGroupId(), "CLASS_GROUP"
                ));
            }
            
            roomSlots.add(roomKey);
            teacherSlots.add(teacherKey);
            classSlots.add(classKey);
            
            if (preferences != null) {
                Map<Long, TeacherPreference> prefMap = preferences.stream()
                    .collect(Collectors.toMap(TeacherPreference::teacherId, p -> p));
                TeacherPreference pref = prefMap.get(a.teacherId());
                if (pref != null && pref.isUnavailable(a.dayOfWeek(), a.period())) {
                    Teacher teacher = teacherMap.get(a.teacherId());
                    String teacherName = teacher != null ? teacher.name() : "未知教师";
                    issues.add(QualityIssue.warning(
                        "教师偏好冲突: " + teacherName + " 不希望在周" + a.dayOfWeek() + "第" + a.period() + "节排课",
                        a.teacherId(), "TEACHER", "建议调整到其他时段"
                    ));
                }
            }
        }
        
        Map<Long, List<LessonAssignment>> courseAssignments = assignments.stream()
            .collect(Collectors.groupingBy(LessonAssignment::courseId));
        
        for (Map.Entry<Long, List<LessonAssignment>> entry : courseAssignments.entrySet()) {
            List<LessonAssignment> courseList = entry.getValue();
            Course course = courseMap.get(entry.getKey());
            String courseName = course != null ? course.name() : "未知课程";
            
            if (courseList.size() > 1) {
                Set<Integer> days = courseList.stream()
                    .map(LessonAssignment::dayOfWeek)
                    .collect(Collectors.toSet());
                if (days.size() == 1) {
                    issues.add(QualityIssue.warning(
                        "课程集中: " + courseName + " 所有课时集中在同一天",
                        entry.getKey(), "COURSE", "建议分散到不同天"
                    ));
                }
            }
        }
        
        return issues;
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
        if (preferences == null || preferences.isEmpty()) return 0;
        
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
    
    private int countSoftConflictsFromAssignments(List<LessonAssignment> assignments) {
        Map<Long, List<LessonAssignment>> courseAssignments = assignments.stream()
            .collect(Collectors.groupingBy(LessonAssignment::courseId));
        
        int conflicts = 0;
        for (List<LessonAssignment> courseList : courseAssignments.values()) {
            if (courseList.size() > 1) {
                Set<Integer> days = courseList.stream()
                    .map(LessonAssignment::dayOfWeek)
                    .collect(Collectors.toSet());
                if (days.size() == 1) {
                    conflicts++;
                }
            }
        }
        
        return conflicts;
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
}
