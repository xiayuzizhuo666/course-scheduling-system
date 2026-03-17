package com.ics.edu.scheduling.core.model;

import java.util.List;
import java.util.Map;

public record ScheduleQualityReport(
    String semesterId,
    String algorithmType,
    long computationTimeMs,
    double overallScore,
    double complianceRate,
    double teacherSatisfactionScore,
    double distributionBalanceIndex,
    double roomUtilizationRate,
    int totalAssignments,
    int hardConflictCount,
    int softConflictCount,
    int estimatedManualAdjustments,
    Map<String, Double> detailedScores,
    List<QualityIssue> issues,
    Map<String, Object> algorithmMetrics
) {
    public static final double COMPLIANCE_THRESHOLD = 0.95;
    public static final double GOOD_SATISFACTION_THRESHOLD = 4.0;
    public static final double GOOD_BALANCE_THRESHOLD = 0.8;
    
    public boolean isCompliant() {
        return complianceRate >= COMPLIANCE_THRESHOLD;
    }
    
    public boolean isHighQuality() {
        return overallScore >= 80.0 && complianceRate >= COMPLIANCE_THRESHOLD;
    }
    
    public String getQualityLevel() {
        if (overallScore >= 90) return "优秀";
        if (overallScore >= 80) return "良好";
        if (overallScore >= 70) return "中等";
        if (overallScore >= 60) return "及格";
        return "不及格";
    }
}
