package com.ics.edu.scheduling.core.model;

public record CopyOptions(
    boolean overwriteExisting,
    boolean skipConflicts,
    boolean copyTeacherPreferences,
    boolean validateAfterCopy
) {
    public static CopyOptions defaultOptions() {
        return new CopyOptions(false, true, false, true);
    }
    
    public static CopyOptions forceOverwrite() {
        return new CopyOptions(true, false, false, true);
    }
}
