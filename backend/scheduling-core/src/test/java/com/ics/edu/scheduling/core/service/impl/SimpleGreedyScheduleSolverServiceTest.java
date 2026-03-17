package com.ics.edu.scheduling.core.service.impl;

import com.ics.edu.scheduling.common.exception.BusinessException;
import com.ics.edu.scheduling.core.domain.ClassGroup;
import com.ics.edu.scheduling.core.domain.Course;
import com.ics.edu.scheduling.core.domain.Room;
import com.ics.edu.scheduling.core.domain.Teacher;
import com.ics.edu.scheduling.core.domain.Timeslot;
import com.ics.edu.scheduling.core.model.ScheduleProblem;
import com.ics.edu.scheduling.core.model.ScheduleResult;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

class SimpleGreedyScheduleSolverServiceTest {

    private final SimpleGreedyScheduleSolverService service = new SimpleGreedyScheduleSolverService();

    @Test
    void shouldGenerateAssignmentsEqualWeeklyHours() {
        ScheduleProblem problem = new ScheduleProblem(
                List.of(new Teacher(1L, "T1", "CS", "教授")),
                List.of(new ClassGroup(1L, "C1", "CS", 2022)),
                List.of(new Room(1L, "A101", "主校区", 80, true)),
                List.of(new Timeslot(1, 1), new Timeslot(1, 2), new Timeslot(1, 3)),
                List.of(new Course(1L, "课程1", 2, 40, true, 1L, 1L))
        );

        ScheduleResult result = service.solve("2026-Spring", problem);

        Assertions.assertEquals(2, result.assignments().size());
        Assertions.assertEquals(0, result.hardConflictCount());
    }

    @Test
    void shouldThrowWhenNoFeasibleRoom() {
        ScheduleProblem problem = new ScheduleProblem(
                List.of(new Teacher(1L, "T1", "CS", "教授")),
                List.of(new ClassGroup(1L, "C1", "CS", 2022)),
                List.of(new Room(1L, "A101", "主校区", 20, false)),
                List.of(new Timeslot(1, 1)),
                List.of(new Course(1L, "课程1", 1, 40, true, 1L, 1L))
        );

        Assertions.assertThrows(BusinessException.class, () -> service.solve("2026-Spring", problem));
    }
}
