package com.ics.edu.scheduling.core.model;

import java.util.List;

public record CopyResult(
    boolean success,
    String sourceSemesterId,
    String targetSemesterId,
    int copiedCount,
    int skippedCount,
    int conflictCount,
    List<CopyConflict> conflicts,
    String errorMessage
) {
    public static CopyResult success(String source, String target, int copied, int skipped, int conflicts) {
        return new CopyResult(true, source, target, copied, skipped, conflicts, List.of(), null);
    }
    
    public static CopyResult failure(String errorMessage) {
        return new CopyResult(false, null, null, 0, 0, 0, List.of(), errorMessage);
    }
}
