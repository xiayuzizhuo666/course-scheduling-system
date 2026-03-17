package com.ics.edu.scheduling.core.service;

import com.ics.edu.scheduling.core.domain.LessonAssignment;
import com.ics.edu.scheduling.core.model.QualityIssue;
import com.ics.edu.scheduling.core.model.ScheduleProblem;
import com.ics.edu.scheduling.core.model.ScheduleQualityReport;
import com.ics.edu.scheduling.core.model.TeacherPreference;
import java.util.List;
import java.util.Map;

public interface ScheduleQualityEvaluator {
    
    ScheduleQualityReport evaluate(
        String semesterId,
        String algorithmType,
        List<LessonAssignment> assignments,
        ScheduleProblem problem,
        List<TeacherPreference> preferences,
        long computationTimeMs,
        Map<String, Object> algorithmMetrics
    );
    
    double calculateOverallScore(List<LessonAssignment> assignments, ScheduleProblem problem, List<TeacherPreference> preferences);
    
    double calculateComplianceRate(List<LessonAssignment> assignments, ScheduleProblem problem);
    
    double calculateTeacherSatisfaction(List<LessonAssignment> assignments, List<TeacherPreference> preferences);
    
    double calculateDistributionBalance(List<LessonAssignment> assignments);
    
    double calculateRoomUtilization(List<LessonAssignment> assignments, ScheduleProblem problem);
    
    int estimateManualAdjustments(List<LessonAssignment> assignments, ScheduleProblem problem);
    
    List<QualityIssue> identifyIssues(List<LessonAssignment> assignments, ScheduleProblem problem, List<TeacherPreference> preferences);
}
