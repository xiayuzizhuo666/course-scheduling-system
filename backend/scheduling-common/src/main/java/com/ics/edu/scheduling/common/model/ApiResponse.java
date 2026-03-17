package com.ics.edu.scheduling.common.model;

public record ApiResponse<T>(int code, String message, T data, String traceId) {

    public static <T> ApiResponse<T> success(T data, String traceId) {
        return new ApiResponse<>(200, "success", data, traceId);
    }

    public static <T> ApiResponse<T> fail(int code, String message, T data, String traceId) {
        return new ApiResponse<>(code, message, data, traceId);
    }
}
