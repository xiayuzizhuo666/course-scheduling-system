package com.ics.edu.scheduling.core.domain;

public record LessonAssignment(Long assignmentId,
                               Long courseId,
                               String courseName,
                               Long teacherId,
                               Long classGroupId,
                               Long roomId,
                               String roomCode,
                               Integer dayOfWeek,
                               Integer period,
                               String semesterId) {
    public LessonAssignment(Long assignmentId, Long courseId, String courseName,
                           Long teacherId, Long classGroupId, Long roomId, String roomCode,
                           Integer dayOfWeek, Integer period) {
        this(assignmentId, courseId, courseName, teacherId, classGroupId, roomId, roomCode, dayOfWeek, period, null);
    }
}
