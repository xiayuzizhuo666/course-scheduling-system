package com.ics.edu.scheduling.core.model;

import java.util.List;

public record SchedulingConfig(
    int maxIterations,
    int populationSize,
    double mutationRate,
    double crossoverRate,
    double initialTemperature,
    double coolingRate,
    List<TeacherPreference> teacherPreferences,
    ConstraintWeights constraintWeights,
    boolean enableMultiObjective
) {
    public SchedulingConfig() {
        this(1000, 50, 0.1, 0.8, 1000.0, 0.995, List.of(), new ConstraintWeights(), true);
    }
    
    public static SchedulingConfig defaultConfig() {
        return new SchedulingConfig();
    }
    
    public static SchedulingConfig geneticDefault() {
        return new SchedulingConfig(2000, 100, 0.15, 0.85, 0, 0, List.of(), new ConstraintWeights(), true);
    }
    
    public static SchedulingConfig simulatedAnnealingDefault() {
        return new SchedulingConfig(50000, 0, 0, 0, 10000.0, 0.9995, List.of(), new ConstraintWeights(), true);
    }
}
