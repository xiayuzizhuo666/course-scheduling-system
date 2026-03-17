package com.ics.edu.scheduling.core.domain;

import java.time.LocalDate;

public record Semester(
    Long id,
    String semesterId,
    String name,
    LocalDate startDate,
    LocalDate endDate,
    Integer teachingWeeks,
    Boolean isActive,
    Boolean isCurrent
) {
    public boolean isValid() {
        return startDate != null && endDate != null && startDate.isBefore(endDate);
    }
    
    public boolean containsDate(LocalDate date) {
        return date != null && 
               (startDate == null || !date.isBefore(startDate)) &&
               (endDate == null || !date.isAfter(endDate));
    }
    
    public long getDurationDays() {
        if (startDate == null || endDate == null) return 0;
        return java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }
}
