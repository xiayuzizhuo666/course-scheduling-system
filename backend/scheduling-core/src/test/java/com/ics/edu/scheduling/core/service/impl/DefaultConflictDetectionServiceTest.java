package com.ics.edu.scheduling.core.service.impl;

import com.ics.edu.scheduling.core.domain.LessonAssignment;
import com.ics.edu.scheduling.core.model.ConflictItem;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

class DefaultConflictDetectionServiceTest {

    private final DefaultConflictDetectionService service = new DefaultConflictDetectionService();

    @Test
    void shouldDetectRoomTeacherAndClassConflicts() {
        LessonAssignment a = new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1);
        LessonAssignment b = new LessonAssignment(2L, 2L, "操作系统", 1L, 2L, 1L, "A101", 1, 1);
        LessonAssignment c = new LessonAssignment(3L, 3L, "软件工程", 2L, 1L, 2L, "A102", 1, 1);

        List<ConflictItem> result = service.detect(List.of(a, b, c));

        Assertions.assertTrue(result.stream().anyMatch(item -> "ROOM_CONFLICT".equals(item.type())));
        Assertions.assertTrue(result.stream().anyMatch(item -> "TEACHER_CONFLICT".equals(item.type())));
        Assertions.assertTrue(result.stream().anyMatch(item -> "CLASS_CONFLICT".equals(item.type())));
    }

    @Test
    void shouldReturnEmptyWhenNoConflicts() {
        LessonAssignment a = new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1);
        LessonAssignment b = new LessonAssignment(2L, 2L, "操作系统", 2L, 2L, 2L, "A102", 2, 1);

        List<ConflictItem> result = service.detect(List.of(a, b));

        Assertions.assertTrue(result.isEmpty());
    }
}
