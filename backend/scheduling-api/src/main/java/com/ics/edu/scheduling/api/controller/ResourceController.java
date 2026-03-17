package com.ics.edu.scheduling.api.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ics.edu.scheduling.common.exception.BusinessException;
import com.ics.edu.scheduling.common.model.ApiResponse;
import com.ics.edu.scheduling.common.model.TraceContext;
import com.ics.edu.scheduling.core.domain.ClassGroup;
import com.ics.edu.scheduling.core.domain.Course;
import com.ics.edu.scheduling.core.domain.Room;
import com.ics.edu.scheduling.core.domain.Teacher;
import com.ics.edu.scheduling.infrastructure.repository.InMemoryBaseDataRepository;
import jakarta.validation.Valid;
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

import java.util.Map;

@RestController
@RequestMapping("/api/v1/resources")
public class ResourceController {

    private final InMemoryBaseDataRepository repository;

    public ResourceController(InMemoryBaseDataRepository repository) {
        this.repository = repository;
    }

    @SaCheckPermission("schedule:query")
    @GetMapping("/overview")
    public ApiResponse<Map<String, Object>> overview() {
        return ApiResponse.success(Map.of(
                "teachers", repository.teachers(),
                "classGroups", repository.classGroups(),
                "rooms", repository.rooms(),
                "courses", repository.courses(),
                "timeslots", repository.defaultTimeslots()), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("resource:manage")
    @GetMapping("/teachers")
    public ApiResponse<Object> listTeachers() {
        return ApiResponse.success(repository.teachers(), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("resource:manage")
    @PostMapping("/teachers")
    public ApiResponse<Teacher> createTeacher(@RequestBody @Valid TeacherRequest request) {
        Teacher teacher = repository.createTeacher(request.name(), request.department(), request.title());
        return ApiResponse.success(teacher, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("resource:manage")
    @PutMapping("/teachers/{id}")
    public ApiResponse<Teacher> updateTeacher(@PathVariable Long id, @RequestBody @Valid TeacherRequest request) {
        Teacher teacher = repository.updateTeacher(id, request.name(), request.department(), request.title());
        return ApiResponse.success(teacher, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("resource:manage")
    @DeleteMapping("/teachers/{id}")
    public ApiResponse<Map<String, Object>> deleteTeacher(@PathVariable Long id) {
        if (repository.courses().stream().anyMatch(course -> course.teacherId().equals(id))) {
            throw new BusinessException(409, "教师已被课程引用，无法删除");
        }
        repository.deleteTeacher(id);
        return ApiResponse.success(Map.of("deleted", true), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("resource:manage")
    @GetMapping("/rooms")
    public ApiResponse<Object> listRooms() {
        return ApiResponse.success(repository.rooms(), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("resource:manage")
    @PostMapping("/rooms")
    public ApiResponse<Room> createRoom(@RequestBody @Valid RoomRequest request) {
        Room room = repository.createRoom(request.code(), request.campus(), request.capacity(), request.multimedia());
        return ApiResponse.success(room, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("resource:manage")
    @PutMapping("/rooms/{id}")
    public ApiResponse<Room> updateRoom(@PathVariable Long id, @RequestBody @Valid RoomRequest request) {
        Room room = repository.updateRoom(id, request.code(), request.campus(), request.capacity(), request.multimedia());
        return ApiResponse.success(room, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("resource:manage")
    @DeleteMapping("/rooms/{id}")
    public ApiResponse<Map<String, Object>> deleteRoom(@PathVariable Long id) {
        repository.findRoom(id);
        repository.deleteRoom(id);
        return ApiResponse.success(Map.of("deleted", true), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("resource:manage")
    @GetMapping("/class-groups")
    public ApiResponse<Object> listClassGroups() {
        return ApiResponse.success(repository.classGroups(), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("resource:manage")
    @PostMapping("/class-groups")
    public ApiResponse<ClassGroup> createClassGroup(@RequestBody @Valid ClassGroupRequest request) {
        ClassGroup classGroup = repository.createClassGroup(request.name(), request.major(), request.grade());
        return ApiResponse.success(classGroup, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("resource:manage")
    @PutMapping("/class-groups/{id}")
    public ApiResponse<ClassGroup> updateClassGroup(@PathVariable Long id, @RequestBody @Valid ClassGroupRequest request) {
        ClassGroup classGroup = repository.updateClassGroup(id, request.name(), request.major(), request.grade());
        return ApiResponse.success(classGroup, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("resource:manage")
    @DeleteMapping("/class-groups/{id}")
    public ApiResponse<Map<String, Object>> deleteClassGroup(@PathVariable Long id) {
        if (repository.courses().stream().anyMatch(course -> course.classGroupId().equals(id))) {
            throw new BusinessException(409, "班级已被课程引用，无法删除");
        }
        repository.deleteClassGroup(id);
        return ApiResponse.success(Map.of("deleted", true), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("resource:manage")
    @GetMapping("/courses")
    public ApiResponse<Object> listCourses() {
        return ApiResponse.success(repository.courses(), TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("resource:manage")
    @PostMapping("/courses")
    public ApiResponse<Course> createCourse(@RequestBody @Valid CourseRequest request) {
        Course course = repository.createCourse(
                request.name(),
                request.weeklyHours(),
                request.studentCount(),
                request.requireMultimedia(),
                request.teacherId(),
                request.classGroupId());
        return ApiResponse.success(course, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("resource:manage")
    @PutMapping("/courses/{id}")
    public ApiResponse<Course> updateCourse(@PathVariable Long id, @RequestBody @Valid CourseRequest request) {
        Course course = repository.updateCourse(
                id,
                request.name(),
                request.weeklyHours(),
                request.studentCount(),
                request.requireMultimedia(),
                request.teacherId(),
                request.classGroupId());
        return ApiResponse.success(course, TraceContext.getOrCreateTraceId());
    }

    @SaCheckPermission("resource:manage")
    @DeleteMapping("/courses/{id}")
    public ApiResponse<Map<String, Object>> deleteCourse(@PathVariable Long id) {
        repository.deleteCourse(id);
        return ApiResponse.success(Map.of("deleted", true), TraceContext.getOrCreateTraceId());
    }

    public record TeacherRequest(@NotBlank String name, @NotBlank String department, @NotBlank String title) {
    }

    public record RoomRequest(@NotBlank String code,
                              @NotBlank String campus,
                              @NotNull @Min(1) Integer capacity,
                              @NotNull Boolean multimedia) {
    }

    public record ClassGroupRequest(@NotBlank String name, @NotBlank String major, @NotNull @Min(2000) Integer grade) {
    }

    public record CourseRequest(@NotBlank String name,
                                @NotNull @Min(1) Integer weeklyHours,
                                @NotNull @Min(1) Integer studentCount,
                                @NotNull Boolean requireMultimedia,
                                @NotNull Long teacherId,
                                @NotNull Long classGroupId) {
    }
}
