package com.ics.edu.scheduling.core.service.impl;

import com.ics.edu.scheduling.core.domain.ClassGroup;
import com.ics.edu.scheduling.core.domain.Course;
import com.ics.edu.scheduling.core.domain.LessonAssignment;
import com.ics.edu.scheduling.core.domain.Room;
import com.ics.edu.scheduling.core.domain.Teacher;
import com.ics.edu.scheduling.core.domain.Timeslot;
import com.ics.edu.scheduling.core.model.EnhancedScheduleResult;
import com.ics.edu.scheduling.core.model.SchedulingConfig;
import com.ics.edu.scheduling.core.model.ScheduleProblem;
import com.ics.edu.scheduling.core.model.ScheduleQualityReport;
import com.ics.edu.scheduling.core.model.TeacherPreference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimulatedAnnealingScheduleSolverTest {

    private SimulatedAnnealingScheduleSolver solver;
    private ScheduleProblem testProblem;
    private SchedulingConfig testConfig;

    @BeforeEach
    void setUp() {
        solver = new SimulatedAnnealingScheduleSolver();
        
        List<Teacher> teachers = new ArrayList<>();
        teachers.add(new Teacher(1L, "张老师", "计算机学院", "教授"));
        teachers.add(new Teacher(2L, "李老师", "计算机学院", "副教授"));
        
        List<ClassGroup> classGroups = new ArrayList<>();
        classGroups.add(new ClassGroup(1L, "计科2201", "计算机科学与技术", 2022));
        classGroups.add(new ClassGroup(2L, "软工2201", "软件工程", 2022));
        
        List<Room> rooms = new ArrayList<>();
        rooms.add(new Room(1L, "A101", "主校区", 60, true));
        rooms.add(new Room(2L, "A102", "主校区", 50, false));
        rooms.add(new Room(3L, "B201", "分校区", 80, true));
        
        List<Timeslot> timeslots = new ArrayList<>();
        for (int day = 1; day <= 5; day++) {
            for (int period = 1; period <= 5; period++) {
                timeslots.add(new Timeslot(day, period));
            }
        }
        
        List<Course> courses = new ArrayList<>();
        courses.add(new Course(1L, "数据结构", 2, 45, true, 1L, 1L));
        courses.add(new Course(2L, "操作系统", 2, 45, true, 1L, 1L));
        courses.add(new Course(3L, "软件工程", 2, 38, false, 2L, 2L));
        
        testProblem = new ScheduleProblem(teachers, classGroups, rooms, timeslots, courses);
        testConfig = SchedulingConfig.simulatedAnnealingDefault();
    }

    @Test
    @DisplayName("Should return correct algorithm name and type")
    void testAlgorithmInfo() {
        assertEquals("模拟退火算法排课求解器", solver.getAlgorithmName());
        assertEquals("SIMULATED_ANNEALING", solver.getAlgorithmType());
    }

    @Test
    @DisplayName("Should support multi-objective optimization")
    void testSupportsMultiObjective() {
        assertTrue(solver.supportsMultiObjective());
    }

    @Test
    @DisplayName("Should solve scheduling problem successfully")
    void testSolveBasicProblem() {
        EnhancedScheduleResult result = solver.solve("2026-Spring", testProblem, testConfig);
        
        assertNotNull(result);
        assertEquals("2026-Spring", result.semesterId());
        assertNotNull(result.assignments());
        assertFalse(result.assignments().isEmpty());
        assertEquals("SIMULATED_ANNEALING", result.algorithmUsed());
    }

    @Test
    @DisplayName("Should generate valid assignments")
    void testValidAssignments() {
        EnhancedScheduleResult result = solver.solve("2026-Spring", testProblem, testConfig);
        
        for (LessonAssignment assignment : result.assignments()) {
            assertNotNull(assignment.courseId());
            assertNotNull(assignment.teacherId());
            assertNotNull(assignment.classGroupId());
            assertNotNull(assignment.roomId());
            assertTrue(assignment.dayOfWeek() >= 1 && assignment.dayOfWeek() <= 5);
            assertTrue(assignment.period() >= 1 && assignment.period() <= 5);
        }
    }

    @Test
    @DisplayName("Should produce quality report")
    void testQualityReport() {
        EnhancedScheduleResult result = solver.solve("2026-Spring", testProblem, testConfig);
        
        ScheduleQualityReport report = result.qualityReport();
        assertNotNull(report);
        assertEquals("SIMULATED_ANNEALING", report.algorithmType());
        assertTrue(report.overallScore() >= 0 && report.overallScore() <= 100);
        assertTrue(report.complianceRate() >= 0 && report.complianceRate() <= 1);
    }

    @Test
    @DisplayName("Should handle teacher preferences")
    void testTeacherPreferences() {
        List<TeacherPreference> preferences = new ArrayList<>();
        preferences.add(new TeacherPreference(
            1L,
            List.of(1, 2, 3),
            List.of(2, 3, 4),
            List.of(5),
            List.of(1, 5),
            List.of(1L),
            1.0
        ));
        
        SchedulingConfig configWithPrefs = new SchedulingConfig(
            testConfig.maxIterations(),
            testConfig.populationSize(),
            testConfig.mutationRate(),
            testConfig.crossoverRate(),
            testConfig.initialTemperature(),
            testConfig.coolingRate(),
            preferences,
            testConfig.constraintWeights(),
            true
        );
        
        EnhancedScheduleResult result = solver.solve("2026-Spring", testProblem, configWithPrefs);
        
        assertNotNull(result);
        assertNotNull(result.qualityReport());
    }

    @Test
    @DisplayName("Should complete within reasonable time")
    void testPerformance() {
        long startTime = System.currentTimeMillis();
        
        EnhancedScheduleResult result = solver.solve("2026-Spring", testProblem, testConfig);
        
        long computationTime = System.currentTimeMillis() - startTime;
        
        assertNotNull(result);
        assertTrue(computationTime < 120000, "Algorithm should complete within 2 minutes");
    }
}
