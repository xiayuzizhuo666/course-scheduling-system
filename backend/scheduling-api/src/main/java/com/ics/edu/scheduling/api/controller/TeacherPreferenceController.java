package com.ics.edu.scheduling.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.ics.edu.scheduling.common.model.ApiResponse;
import com.ics.edu.scheduling.common.model.TraceContext;
import com.ics.edu.scheduling.core.model.TeacherPreference;
import com.ics.edu.scheduling.infrastructure.entity.TeacherPreferenceEntity;
import com.ics.edu.scheduling.infrastructure.repository.TeacherPreferenceJpaRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/teacher-preferences")
public class TeacherPreferenceController {

    private final TeacherPreferenceJpaRepository preferenceRepository;

    public TeacherPreferenceController(TeacherPreferenceJpaRepository preferenceRepository) {
        this.preferenceRepository = preferenceRepository;
    }

    @SaCheckPermission("preference:read")
    @GetMapping("/teacher/{teacherId}")
    public ApiResponse<List<PreferenceResponse>> getByTeacher(@PathVariable Long teacherId,
                                                               @RequestParam(required = false) String semesterId) {
        List<TeacherPreferenceEntity> entities = semesterId != null 
            ? preferenceRepository.findByTeacherIdAndSemesterId(teacherId, semesterId)
            : preferenceRepository.findByTeacherIdAndIsActiveTrue(teacherId);
        
        List<PreferenceResponse> response = entities.stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
        
        return ApiResponse.success(response, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("preference:read")
    @GetMapping("/semester/{semesterId}")
    public ApiResponse<List<PreferenceResponse>> getBySemester(@PathVariable String semesterId) {
        List<TeacherPreferenceEntity> entities = preferenceRepository.findBySemesterIdAndIsActiveTrue(semesterId);
        
        List<PreferenceResponse> response = entities.stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
        
        return ApiResponse.success(response, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("preference:manage")
    @PostMapping
    public ApiResponse<PreferenceResponse> create(@RequestBody @Valid CreatePreferenceRequest request) {
        Long currentUserId = StpUtil.getLoginIdAsLong();
        
        TeacherPreferenceEntity entity = new TeacherPreferenceEntity();
        entity.setTeacherId(request.teacherId() != null ? request.teacherId() : currentUserId);
        entity.setSemesterId(request.semesterId());
        entity.setPreferenceType(request.preferenceType());
        entity.setDayOfWeek(request.dayOfWeek());
        entity.setStartPeriod(request.startPeriod());
        entity.setEndPeriod(request.endPeriod());
        entity.setRoomId(request.roomId());
        entity.setPriority(request.priority() != null ? request.priority() : 1);
        entity.setWeight(request.weight() != null ? request.weight() : 1.0);
        entity.setIsActive(true);
        entity.setCreatedAt(LocalDateTime.now());
        
        TeacherPreferenceEntity saved = preferenceRepository.save(entity);
        
        return ApiResponse.success(toResponse(saved), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("preference:manage")
    @PutMapping("/{id}")
    public ApiResponse<PreferenceResponse> update(@PathVariable Long id,
                                                    @RequestBody @Valid UpdatePreferenceRequest request) {
        TeacherPreferenceEntity entity = preferenceRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("偏好设置不存在"));
        
        if (request.dayOfWeek() != null) entity.setDayOfWeek(request.dayOfWeek());
        if (request.startPeriod() != null) entity.setStartPeriod(request.startPeriod());
        if (request.endPeriod() != null) entity.setEndPeriod(request.endPeriod());
        if (request.roomId() != null) entity.setRoomId(request.roomId());
        if (request.priority() != null) entity.setPriority(request.priority());
        if (request.weight() != null) entity.setWeight(request.weight());
        entity.setUpdatedAt(LocalDateTime.now());
        
        TeacherPreferenceEntity saved = preferenceRepository.save(entity);
        
        return ApiResponse.success(toResponse(saved), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("preference:manage")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        preferenceRepository.deleteById(id);
        return ApiResponse.success(null, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("preference:manage")
    @DeleteMapping("/teacher/{teacherId}/semester/{semesterId}")
    public ApiResponse<Void> deleteBySemester(@PathVariable Long teacherId, @PathVariable String semesterId) {
        preferenceRepository.deleteByTeacherIdAndSemesterId(teacherId, semesterId);
        return ApiResponse.success(null, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("preference:read")
    @GetMapping("/preview/{teacherId}")
    public ApiResponse<PreferencePreviewResponse> preview(@PathVariable Long teacherId,
                                                           @RequestParam @NotBlank String semesterId) {
        List<TeacherPreferenceEntity> entities = preferenceRepository
            .findByTeacherIdAndSemesterId(teacherId, semesterId);
        
        List<TimeSlotInfo> unavailableSlots = entities.stream()
            .filter(e -> "UNAVAILABLE".equals(e.getPreferenceType()))
            .map(this::toTimeSlotInfo)
            .collect(Collectors.toList());
        
        List<TimeSlotInfo> preferredSlots = entities.stream()
            .filter(e -> "PREFERRED".equals(e.getPreferenceType()))
            .map(this::toTimeSlotInfo)
            .collect(Collectors.toList());
        
        List<Long> preferredRooms = entities.stream()
            .filter(e -> "PREFERRED_ROOM".equals(e.getPreferenceType()))
            .map(TeacherPreferenceEntity::getRoomId)
            .distinct()
            .collect(Collectors.toList());
        
        PreferencePreviewResponse preview = new PreferencePreviewResponse(
            teacherId, semesterId, unavailableSlots, preferredSlots, preferredRooms
        );
        
        return ApiResponse.success(preview, TraceContext.getOrCreateTraceId());
    }

    private PreferenceResponse toResponse(TeacherPreferenceEntity entity) {
        return new PreferenceResponse(
            entity.getId(),
            entity.getTeacherId(),
            entity.getSemesterId(),
            entity.getPreferenceType(),
            entity.getDayOfWeek(),
            entity.getStartPeriod(),
            entity.getEndPeriod(),
            entity.getRoomId(),
            entity.getPriority(),
            entity.getWeight(),
            entity.getIsActive()
        );
    }

    private TimeSlotInfo toTimeSlotInfo(TeacherPreferenceEntity entity) {
        return new TimeSlotInfo(
            entity.getDayOfWeek(),
            entity.getStartPeriod(),
            entity.getEndPeriod(),
            entity.getPriority(),
            entity.getWeight()
        );
    }

    public record CreatePreferenceRequest(
        Long teacherId,
        @NotBlank String semesterId,
        @NotBlank String preferenceType,
        @Min(1) @Max(7) Integer dayOfWeek,
        @Min(1) @Max(12) Integer startPeriod,
        @Min(1) @Max(12) Integer endPeriod,
        Long roomId,
        Integer priority,
        Double weight
    ) {}

    public record UpdatePreferenceRequest(
        @Min(1) @Max(7) Integer dayOfWeek,
        @Min(1) @Max(12) Integer startPeriod,
        @Min(1) @Max(12) Integer endPeriod,
        Long roomId,
        Integer priority,
        Double weight
    ) {}

    public record PreferenceResponse(
        Long id,
        Long teacherId,
        String semesterId,
        String preferenceType,
        Integer dayOfWeek,
        Integer startPeriod,
        Integer endPeriod,
        Long roomId,
        Integer priority,
        Double weight,
        Boolean isActive
    ) {}

    public record PreferencePreviewResponse(
        Long teacherId,
        String semesterId,
        List<TimeSlotInfo> unavailableSlots,
        List<TimeSlotInfo> preferredSlots,
        List<Long> preferredRooms
    ) {}

    public record TimeSlotInfo(
        Integer dayOfWeek,
        Integer startPeriod,
        Integer endPeriod,
        Integer priority,
        Double weight
    ) {}
}
