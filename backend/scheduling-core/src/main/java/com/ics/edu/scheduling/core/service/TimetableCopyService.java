package com.ics.edu.scheduling.core.service;

import com.ics.edu.scheduling.core.model.CopyOptions;
import com.ics.edu.scheduling.core.model.CopyResult;

public interface TimetableCopyService {
    
    CopyResult copyTimetable(String sourceSemesterId, String targetSemesterId, CopyOptions options);
    
    CopyResult copyWithConflictCheck(String sourceSemesterId, String targetSemesterId);
}
