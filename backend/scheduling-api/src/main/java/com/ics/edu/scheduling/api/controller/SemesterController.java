package com.ics.edu.scheduling.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ics.edu.scheduling.common.exception.BusinessException;
import com.ics.edu.scheduling.common.model.ApiResponse;
import com.ics.edu.scheduling.common.model.TraceContext;
import com.ics.edu.scheduling.core.domain.Semester;
import com.ics.edu.scheduling.infrastructure.entity.SemesterEntity;
import com.ics.edu.scheduling.infrastructure.repository.SemesterJpaRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/semesters")
public class SemesterController {

    private final SemesterJpaRepository semesterRepository;

    public SemesterController(SemesterJpaRepository semesterRepository) {
        this.semesterRepository = semesterRepository;
    }

    @SaCheckPermission("semester:read")
    @GetMapping
    public ApiResponse<List<SemesterResponse>> list() {
        List<SemesterEntity> entities = semesterRepository.findByIsActiveTrueOrderByStartDateDesc();
        List<SemesterResponse> response = entities.stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
        return ApiResponse.success(response, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("semester:read")
    @GetMapping("/{semesterId}")
    public ApiResponse<SemesterResponse> get(@PathVariable String semesterId) {
        SemesterEntity entity = semesterRepository.findBySemesterId(semesterId)
            .orElseThrow(() -> new BusinessException(404, "学期不存在"));
        return ApiResponse.success(toResponse(entity), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("semester:read")
    @GetMapping("/current")
    public ApiResponse<SemesterResponse> getCurrent() {
        SemesterEntity entity = semesterRepository.findByIsCurrentTrue()
            .orElseThrow(() -> new BusinessException(404, "未设置当前学期"));
        return ApiResponse.success(toResponse(entity), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("semester:manage")
    @PostMapping
    public ApiResponse<SemesterResponse> create(@RequestBody @Valid CreateSemesterRequest request) {
        if (semesterRepository.findBySemesterId(request.semesterId()).isPresent()) {
            throw new BusinessException(400, "学期ID已存在");
        }
        
        if (request.startDate().isAfter(request.endDate())) {
            throw new BusinessException(400, "开始日期不能晚于结束日期");
        }
        
        SemesterEntity entity = new SemesterEntity();
        entity.setSemesterId(request.semesterId());
        entity.setName(request.name());
        entity.setStartDate(request.startDate());
        entity.setEndDate(request.endDate());
        entity.setTeachingWeeks(request.teachingWeeks());
        entity.setIsActive(true);
        entity.setIsCurrent(false);
        entity.setCreatedAt(LocalDateTime.now());
        
        SemesterEntity saved = semesterRepository.save(entity);
        return ApiResponse.success(toResponse(saved), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("semester:manage")
    @PutMapping("/{semesterId}")
    public ApiResponse<SemesterResponse> update(@PathVariable String semesterId,
                                                  @RequestBody @Valid UpdateSemesterRequest request) {
        SemesterEntity entity = semesterRepository.findBySemesterId(semesterId)
            .orElseThrow(() -> new BusinessException(404, "学期不存在"));
        
        if (request.name() != null) entity.setName(request.name());
        if (request.startDate() != null) entity.setStartDate(request.startDate());
        if (request.endDate() != null) entity.setEndDate(request.endDate());
        if (request.teachingWeeks() != null) entity.setTeachingWeeks(request.teachingWeeks());
        if (request.isActive() != null) entity.setIsActive(request.isActive());
        entity.setUpdatedAt(LocalDateTime.now());
        
        if (entity.getStartDate().isAfter(entity.getEndDate())) {
            throw new BusinessException(400, "开始日期不能晚于结束日期");
        }
        
        SemesterEntity saved = semesterRepository.save(entity);
        return ApiResponse.success(toResponse(saved), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("semester:manage")
    @Transactional
    @PostMapping("/{semesterId}/set-current")
    public ApiResponse<Void> setCurrent(@PathVariable String semesterId) {
        SemesterEntity entity = semesterRepository.findBySemesterId(semesterId)
            .orElseThrow(() -> new BusinessException(404, "学期不存在"));
        
        if (!Boolean.TRUE.equals(entity.getIsActive())) {
            throw new BusinessException(400, "不能将已禁用的学期设为当前学期");
        }
        
        semesterRepository.clearCurrentSemester();
        semesterRepository.setCurrentSemester(semesterId);
        
        return ApiResponse.success(null, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("semester:manage")
    @DeleteMapping("/{semesterId}")
    public ApiResponse<Void> delete(@PathVariable String semesterId) {
        SemesterEntity entity = semesterRepository.findBySemesterId(semesterId)
            .orElseThrow(() -> new BusinessException(404, "学期不存在"));
        
        if (Boolean.TRUE.equals(entity.getIsCurrent())) {
            throw new BusinessException(400, "不能删除当前学期");
        }
        
        semesterRepository.delete(entity);
        return ApiResponse.success(null, TraceContext.getOrCreateTraceId());
    }

    private SemesterResponse toResponse(SemesterEntity entity) {
        return new SemesterResponse(
            entity.getId(),
            entity.getSemesterId(),
            entity.getName(),
            entity.getStartDate(),
            entity.getEndDate(),
            entity.getTeachingWeeks(),
            entity.getIsActive(),
            entity.getIsCurrent()
        );
    }

    public record CreateSemesterRequest(
        @NotBlank String semesterId,
        @NotBlank String name,
        @NotNull java.time.LocalDate startDate,
        @NotNull java.time.LocalDate endDate,
        Integer teachingWeeks
    ) {}

    public record UpdateSemesterRequest(
        String name,
        java.time.LocalDate startDate,
        java.time.LocalDate endDate,
        Integer teachingWeeks,
        Boolean isActive
    ) {}

    public record SemesterResponse(
        Long id,
        String semesterId,
        String name,
        java.time.LocalDate startDate,
        java.time.LocalDate endDate,
        Integer teachingWeeks,
        Boolean isActive,
        Boolean isCurrent
    ) {}
}
