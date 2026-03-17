package com.ics.edu.scheduling.api.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ics.edu.scheduling.common.model.ApiResponse;
import com.ics.edu.scheduling.common.model.TraceContext;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody @Valid LoginRequest request) {
        if (request.password().isBlank()) {
            return ApiResponse.fail(400, "密码不能为空", Map.of(), TraceContext.getOrCreateTraceId());
        }
        if ("admin".equals(request.username()) && !"123456".equals(request.password())) {
            return ApiResponse.fail(401, "用户名或密码错误", Map.of(), TraceContext.getOrCreateTraceId());
        }
        if ("teacher".equals(request.username()) && !"123456".equals(request.password())) {
            return ApiResponse.fail(401, "用户名或密码错误", Map.of(), TraceContext.getOrCreateTraceId());
        }
        if (!"admin".equals(request.username()) && !"teacher".equals(request.username()) && !"123456".equals(request.password())) {
            return ApiResponse.fail(401, "用户名或密码错误", Map.of(), TraceContext.getOrCreateTraceId());
        }

        String userId = switch (request.username()) {
            case "admin" -> "1";
            case "teacher" -> "2";
            default -> "3";
        };
        StpUtil.login(userId);
        return ApiResponse.success(Map.of(
                "token", StpUtil.getTokenValue(),
                "userId", userId,
                "roles", StpUtil.getRoleList()), TraceContext.getOrCreateTraceId());
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me() {
        StpUtil.checkLogin();
        return ApiResponse.success(Map.of(
                "userId", String.valueOf(StpUtil.getLoginId()),
                "roles", StpUtil.getRoleList()), TraceContext.getOrCreateTraceId());
    }

    @PostMapping("/logout")
    public ApiResponse<Map<String, Object>> logout() {
        StpUtil.logout();
        return ApiResponse.success(Map.of("status", "OK"), TraceContext.getOrCreateTraceId());
    }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {
    }
}
