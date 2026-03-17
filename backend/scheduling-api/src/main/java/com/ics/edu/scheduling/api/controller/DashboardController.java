package com.ics.edu.scheduling.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ics.edu.scheduling.common.model.ApiResponse;
import com.ics.edu.scheduling.common.model.TraceContext;
import com.ics.edu.scheduling.infrastructure.repository.InMemoryBaseDataRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final InMemoryBaseDataRepository repository;

    public DashboardController(InMemoryBaseDataRepository repository) {
        this.repository = repository;
    }

    @SaCheckPermission("dashboard:read")
    @GetMapping("/overview")
    public ApiResponse<Map<String, Object>> overview() {
        return ApiResponse.success(Map.of(
                "teacherCount", repository.teachers().size(),
                "roomCount", repository.rooms().size(),
                "classGroupCount", repository.classGroups().size(),
                "courseCount", repository.courses().size()), TraceContext.getOrCreateTraceId());
    }
}
