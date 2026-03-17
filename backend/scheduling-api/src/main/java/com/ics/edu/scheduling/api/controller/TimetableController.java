package com.ics.edu.scheduling.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ics.edu.scheduling.common.exception.BusinessException;
import com.ics.edu.scheduling.common.model.ApiResponse;
import com.ics.edu.scheduling.common.model.TraceContext;
import com.ics.edu.scheduling.core.domain.Course;
import com.ics.edu.scheduling.core.domain.LessonAssignment;
import com.ics.edu.scheduling.core.domain.Room;
import com.ics.edu.scheduling.core.model.ConflictItem;
import com.ics.edu.scheduling.core.model.ScheduleProblem;
import com.ics.edu.scheduling.core.model.ScheduleResult;
import com.ics.edu.scheduling.core.service.ConflictDetectionService;
import com.ics.edu.scheduling.core.service.ScheduleSolverService;
import com.ics.edu.scheduling.infrastructure.repository.InMemoryBaseDataRepository;
import com.ics.edu.scheduling.infrastructure.service.PersistentRepository;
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
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/timetable")
public class TimetableController {

    private final ScheduleSolverService solverService;
    private final ConflictDetectionService conflictDetectionService;
    private final InMemoryBaseDataRepository repository;
    private final PersistentRepository persistentRepository;

    public TimetableController(ScheduleSolverService solverService,
                               ConflictDetectionService conflictDetectionService,
                               InMemoryBaseDataRepository repository,
                               PersistentRepository persistentRepository) {
        this.solverService = solverService;
        this.conflictDetectionService = conflictDetectionService;
        this.repository = repository;
        this.persistentRepository = persistentRepository;
    }

    @SaCheckPermission("schedule:generate")
    @PostMapping("/generate")
    public ApiResponse<Map<String, Object>> generate(@RequestBody @Valid GenerateRequest request) {
        persistentRepository.deleteAssignmentsBySemesterId(request.semesterId());
        
        ScheduleProblem problem = new ScheduleProblem(
                repository.teachers(),
                repository.classGroups(),
                repository.rooms(),
                repository.defaultTimeslots(),
                repository.courses());
        ScheduleResult result = solverService.solve(request.semesterId(), problem);
        
        List<LessonAssignment> normalized = normalizeAssignments(result.assignments(), request.semesterId());
        for (LessonAssignment assignment : normalized) {
            persistentRepository.saveAssignment(assignment);
        }
        
        return ApiResponse.success(buildPayload(request.semesterId()), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("schedule:query")
    @GetMapping("/{semesterId}")
    public ApiResponse<Map<String, Object>> getState(@PathVariable("semesterId") String semesterId) {
        List<LessonAssignment> assignments = persistentRepository.findAssignmentsBySemesterId(semesterId);
        if (assignments.isEmpty()) {
            throw new BusinessException(404, "学期课表不存在");
        }
        return ApiResponse.success(buildPayload(semesterId), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("schedule:query")
    @PostMapping("/{semesterId}/validate")
    public ApiResponse<Map<String, Object>> validate(@PathVariable("semesterId") String semesterId,
                                                      @RequestBody(required = false) ValidateRequest request) {
        List<LessonAssignment> assignments;
        if (request != null && request.assignments() != null) {
            assignments = request.assignments();
        } else {
            assignments = persistentRepository.findAssignmentsBySemesterId(semesterId);
            if (assignments.isEmpty()) {
                throw new BusinessException(404, "学期课表不存在");
            }
        }
        List<ConflictItem> conflicts = conflictDetectionService.detect(assignments);
        return ApiResponse.success(Map.of(
                "semesterId", semesterId,
                "conflicts", conflicts,
                "conflictCount", conflicts.size()), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("schedule:query")
    @PutMapping("/{semesterId}/assignments/{assignmentId}")
    public ApiResponse<Map<String, Object>> updateAssignment(@PathVariable("semesterId") String semesterId,
                                                              @PathVariable("assignmentId") Long assignmentId,
                                                              @RequestBody @Valid UpdateAssignmentRequest request) {
        List<LessonAssignment> assignments = persistentRepository.findAssignmentsBySemesterId(semesterId);
        if (assignments.isEmpty()) {
            throw new BusinessException(404, "学期课表不存在");
        }

        LessonAssignment current = assignments.stream()
                .filter(item -> assignmentId.equals(item.assignmentId()))
                .findFirst()
                .orElseThrow(() -> new BusinessException(404, "排课记录不存在"));

        Room room = repository.findRoom(request.roomId());
        Course course = repository.findCourse(current.courseId());
        if (course.studentCount() != null && room.capacity() != null && room.capacity() < course.studentCount()) {
            throw new BusinessException(422, "教室容量不足");
        }
        if (Boolean.TRUE.equals(course.requireMultimedia()) && !Boolean.TRUE.equals(room.multimedia())) {
            throw new BusinessException(422, "课程要求多媒体教室");
        }

        LessonAssignment updated = new LessonAssignment(
                current.assignmentId(),
                current.courseId(),
                current.courseName(),
                current.teacherId(),
                current.classGroupId(),
                room.id(),
                room.code(),
                request.dayOfWeek(),
                request.period(),
                semesterId);

        List<LessonAssignment> draft = new ArrayList<>(assignments);
        for (int i = 0; i < draft.size(); i++) {
            if (assignmentId.equals(draft.get(i).assignmentId())) {
                draft.set(i, updated);
                break;
            }
        }
        List<ConflictItem> conflicts = conflictDetectionService.detect(draft);
        if (!conflicts.isEmpty()) {
            throw new BusinessException(422, "调整后存在冲突，无法保存");
        }

        persistentRepository.saveAssignment(updated);
        return ApiResponse.success(buildPayload(semesterId), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("schedule:generate")
    @DeleteMapping("/{semesterId}")
    public ApiResponse<Map<String, Object>> clear(@PathVariable("semesterId") String semesterId) {
        persistentRepository.deleteAssignmentsBySemesterId(semesterId);
        return ApiResponse.success(Map.of("deleted", true, "semesterId", semesterId), TraceContext.getOrCreateTraceId());
    }

    private Map<String, Object> buildPayload(String semesterId) {
        List<LessonAssignment> assignments = persistentRepository.findAssignmentsBySemesterId(semesterId);
        List<ConflictItem> conflicts = conflictDetectionService.detect(assignments);
        List<LessonAssignment> sorted = assignments.stream()
                .sorted(Comparator.comparing(LessonAssignment::dayOfWeek)
                        .thenComparing(LessonAssignment::period)
                        .thenComparing(LessonAssignment::courseName))
                .toList();
        return Map.of(
                "semesterId", semesterId,
                "updatedAt", LocalDateTime.now().toString(),
                "assignments", sorted,
                "summary", Map.of(
                        "assignmentCount", sorted.size(),
                        "conflictCount", conflicts.size()),
                "conflicts", conflicts);
    }

    private List<LessonAssignment> normalizeAssignments(List<LessonAssignment> assignments, String semesterId) {
        List<LessonAssignment> normalized = new ArrayList<>();
        long seq = 1L;
        for (LessonAssignment assignment : assignments) {
            normalized.add(new LessonAssignment(
                    assignment.assignmentId() == null ? seq : assignment.assignmentId(),
                    assignment.courseId(),
                    assignment.courseName(),
                    assignment.teacherId(),
                    assignment.classGroupId(),
                    assignment.roomId(),
                    assignment.roomCode(),
                    assignment.dayOfWeek(),
                    assignment.period(),
                    semesterId));
            seq++;
        }
        return normalized;
    }

    public record GenerateRequest(@NotBlank String semesterId) {
    }

    public record ValidateRequest(List<LessonAssignment> assignments) {
    }

    public record UpdateAssignmentRequest(@NotNull Long roomId,
                                          @NotNull @Min(1) @Max(7) Integer dayOfWeek,
                                          @NotNull @Min(1) @Max(12) Integer period) {
    }
}
