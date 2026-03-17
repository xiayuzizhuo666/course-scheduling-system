package com.ics.edu.scheduling.core.model;

import com.ics.edu.scheduling.core.domain.LessonAssignment;
import java.util.List;

public record EnhancedScheduleResult(
    String semesterId,
    List<LessonAssignment> assignments,
    ScheduleQualityReport qualityReport,
    String algorithmUsed,
    int iterationCount,
    boolean converged
) {
    public ScheduleResult toBasicResult() {
        return new ScheduleResult(
            semesterId,
            assignments,
            qualityReport.hardConflictCount(),
            qualityReport.softConflictCount()
        );
    }
}
