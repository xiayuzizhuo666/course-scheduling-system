package com.ics.edu.scheduling.core.model;

import java.util.List;

public record TeacherPreference(
    Long teacherId,
    List<Integer> preferredDays,
    List<Integer> preferredPeriods,
    List<Integer> unavailableDays,
    List<Integer> unavailablePeriods,
    List<Long> preferredRooms,
    double weight
) {
    public TeacherPreference(Long teacherId) {
        this(teacherId, List.of(), List.of(), List.of(), List.of(), List.of(), 1.0);
    }
    
    public boolean isUnavailable(int dayOfWeek, int period) {
        return unavailableDays.contains(dayOfWeek) || unavailablePeriods.contains(period);
    }
    
    public boolean isPreferred(int dayOfWeek, int period) {
        return preferredDays.contains(dayOfWeek) || preferredPeriods.contains(period);
    }
    
    public double calculateSatisfaction(int dayOfWeek, int period, Long roomId) {
        double satisfaction = 0.0;
        
        if (isUnavailable(dayOfWeek, period)) {
            return -1.0;
        }
        
        if (preferredDays.contains(dayOfWeek)) {
            satisfaction += 0.3;
        }
        if (preferredPeriods.contains(period)) {
            satisfaction += 0.3;
        }
        if (preferredRooms.contains(roomId)) {
            satisfaction += 0.4;
        }
        
        return satisfaction * weight;
    }
}
