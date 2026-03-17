package com.ics.edu.scheduling.core.service;

import com.ics.edu.scheduling.core.model.ExportRequest;
import com.ics.edu.scheduling.core.model.ExportResult;

public interface TimetableExportService {
    
    ExportResult exportTimetable(ExportRequest request);
    
    String generateFileName(ExportRequest request, String entityName);
}
