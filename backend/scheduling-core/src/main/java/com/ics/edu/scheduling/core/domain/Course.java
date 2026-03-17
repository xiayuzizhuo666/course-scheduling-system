package com.ics.edu.scheduling.core.domain;

public record Course(Long id,
                     String name,
                     Integer weeklyHours,
                     Integer studentCount,
                     Boolean requireMultimedia,
                     Long teacherId,
                     Long classGroupId) {
}
