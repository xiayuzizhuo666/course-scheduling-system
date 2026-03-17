package com.ics.edu.scheduling.core.model;

public record ConflictItem(String type, String message, Long leftCourseId, Long rightCourseId) {
}
