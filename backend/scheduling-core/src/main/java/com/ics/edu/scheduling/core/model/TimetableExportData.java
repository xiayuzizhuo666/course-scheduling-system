package com.ics.edu.scheduling.core.model;

import com.ics.edu.scheduling.core.domain.LessonAssignment;
import java.util.List;

public record TimetableExportData(
    String semesterId,
    String dimensionName,
    String entityName,
    List<LessonAssignment> assignments,
    List<LessonAssignmentDetail> details
) {
    public record LessonAssignmentDetail(
        Long assignmentId,
        String courseName,
        String teacherName,
        String className,
        String roomCode,
        String timeSlot,
        Integer dayOfWeek,
        Integer period
    ) {}
}
