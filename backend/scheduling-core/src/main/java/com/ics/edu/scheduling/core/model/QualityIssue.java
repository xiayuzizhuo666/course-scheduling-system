package com.ics.edu.scheduling.core.model;

public record QualityIssue(
    String type,
    String severity,
    String description,
    Long relatedEntityId,
    String relatedEntityType,
    String suggestion
) {
    public static final String SEVERITY_CRITICAL = "critical";
    public static final String SEVERITY_WARNING = "warning";
    public static final String SEVERITY_INFO = "info";
    
    public static QualityIssue critical(String description, Long entityId, String entityType) {
        return new QualityIssue("conflict", SEVERITY_CRITICAL, description, entityId, entityType, "需要手动调整");
    }
    
    public static QualityIssue warning(String description, Long entityId, String entityType, String suggestion) {
        return new QualityIssue("warning", SEVERITY_WARNING, description, entityId, entityType, suggestion);
    }
    
    public static QualityIssue info(String description, String suggestion) {
        return new QualityIssue("info", SEVERITY_INFO, description, null, null, suggestion);
    }
}
