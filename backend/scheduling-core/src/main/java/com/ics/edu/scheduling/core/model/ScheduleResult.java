package com.ics.edu.scheduling.core.model;

import com.ics.edu.scheduling.core.domain.LessonAssignment;

import java.util.List;

public record ScheduleResult(String semesterId,
                             List<LessonAssignment> assignments,
                             Integer hardConflictCount,
                             Integer softPenalty) {
}
