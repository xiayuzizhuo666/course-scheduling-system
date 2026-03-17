package com.ics.edu.scheduling.core.model;

import java.util.List;

public record ExportRequest(
    String semesterId,
    ExportDimension dimension,
    List<Long> entityIds,
    ExportFormat format
) {
    public enum ExportDimension {
        CLASS_GROUP,
        TEACHER,
        ROOM,
        ALL
    }
    
    public enum ExportFormat {
        EXCEL,
        PDF
    }
}
