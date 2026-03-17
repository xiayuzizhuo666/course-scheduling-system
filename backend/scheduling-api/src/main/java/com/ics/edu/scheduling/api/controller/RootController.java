package com.ics.edu.scheduling.api.controller;

import com.ics.edu.scheduling.common.model.ApiResponse;
import com.ics.edu.scheduling.common.model.TraceContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class RootController {

    @GetMapping("/")
    public ApiResponse<Map<String, Object>> root() {
        return ApiResponse.success(
            Map.of(
                "name", "智能课程排课系统 API",
                "version", "3.0.0",
                "status", "running",
                "docs", "/api/v1"
            ),
            TraceContext.getOrCreateTraceId()
        );
    }
}
