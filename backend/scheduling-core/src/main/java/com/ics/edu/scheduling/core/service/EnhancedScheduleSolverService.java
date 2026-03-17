package com.ics.edu.scheduling.core.service;

import com.ics.edu.scheduling.core.model.EnhancedScheduleResult;
import com.ics.edu.scheduling.core.model.SchedulingConfig;
import com.ics.edu.scheduling.core.model.ScheduleProblem;

public interface EnhancedScheduleSolverService {
    
    String getAlgorithmName();
    
    String getAlgorithmType();
    
    EnhancedScheduleResult solve(String semesterId, ScheduleProblem problem, SchedulingConfig config);
    
    default boolean supportsMultiObjective() {
        return true;
    }
    
    default int getRecommendedMaxIterations() {
        return 1000;
    }
}
