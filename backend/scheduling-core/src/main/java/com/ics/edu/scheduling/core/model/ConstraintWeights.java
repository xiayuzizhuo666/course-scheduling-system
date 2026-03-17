package com.ics.edu.scheduling.core.model;

public record ConstraintWeights(
    double teacherConflictWeight,
    double roomConflictWeight,
    double classConflictWeight,
    double teacherPreferenceWeight,
    double distributionBalanceWeight,
    double roomUtilizationWeight,
    double consecutivePeriodsWeight,
    double sameDayPenaltyWeight
) {
    public ConstraintWeights() {
        this(100.0, 100.0, 100.0, 10.0, 5.0, 3.0, 2.0, 3.0);
    }
    
    public static ConstraintWeights strict() {
        return new ConstraintWeights(1000.0, 1000.0, 1000.0, 50.0, 20.0, 10.0, 5.0, 10.0);
    }
    
    public static ConstraintWeights relaxed() {
        return new ConstraintWeights(50.0, 50.0, 50.0, 5.0, 2.0, 1.0, 1.0, 1.0);
    }
}
