package com.ics.edu.scheduling.core.model;

public record ExportResult(
    boolean success,
    String fileName,
    String filePath,
    byte[] fileData,
    String errorMessage,
    long exportTimeMs,
    int recordCount
) {
    public static ExportResult success(String fileName, byte[] fileData, int recordCount, long exportTimeMs) {
        return new ExportResult(true, fileName, null, fileData, null, exportTimeMs, recordCount);
    }
    
    public static ExportResult failure(String errorMessage) {
        return new ExportResult(false, null, null, null, errorMessage, 0, 0);
    }
}
