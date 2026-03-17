package com.ics.edu.scheduling.api.exception;

import com.ics.edu.scheduling.common.exception.BusinessException;
import com.ics.edu.scheduling.common.model.ApiResponse;
import com.ics.edu.scheduling.common.model.TraceContext;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Map<String, Object>> handleBusiness(BusinessException ex) {
        return ApiResponse.fail(ex.getCode(), ex.getMessage(), Map.of(), TraceContext.getOrCreateTraceId());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class, ConstraintViolationException.class, HttpMessageNotReadableException.class})
    public ApiResponse<Map<String, Object>> handleValidation(Exception ex) {
        return ApiResponse.fail(400, "请求参数不合法", Map.of("detail", ex.getMessage()), TraceContext.getOrCreateTraceId());
    }

    @ExceptionHandler(NotLoginException.class)
    public ApiResponse<Map<String, Object>> handleNotLogin(NotLoginException ex) {
        return ApiResponse.fail(401, "未登录或登录已失效", Map.of("detail", ex.getMessage()), TraceContext.getOrCreateTraceId());
    }

    @ExceptionHandler(NotPermissionException.class)
    public ApiResponse<Map<String, Object>> handleNoPermission(NotPermissionException ex) {
        return ApiResponse.fail(403, "无操作权限", Map.of("detail", ex.getMessage()), TraceContext.getOrCreateTraceId());
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ApiResponse<Map<String, Object>> handleNotFound(NoHandlerFoundException ex) {
        return ApiResponse.fail(404, "请求的资源不存在", Map.of("detail", "路径 " + ex.getRequestURL() + " 未找到"), TraceContext.getOrCreateTraceId());
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Map<String, Object>> handleUnknown(Exception ex) {
        return ApiResponse.fail(500, "系统异常", Map.of("detail", ex.getMessage()), TraceContext.getOrCreateTraceId());
    }
}
