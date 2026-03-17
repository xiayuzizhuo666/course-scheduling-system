package com.ics.edu.scheduling.core.service.impl;

import com.ics.edu.scheduling.core.domain.ClassGroup;
import com.ics.edu.scheduling.core.domain.Course;
import com.ics.edu.scheduling.core.domain.Room;
import com.ics.edu.scheduling.core.domain.Teacher;
import com.ics.edu.scheduling.core.domain.Timeslot;
import com.ics.edu.scheduling.core.model.EnhancedScheduleResult;
import com.ics.edu.scheduling.core.model.SchedulingConfig;
import com.ics.edu.scheduling.core.model.ScheduleProblem;
import com.ics.edu.scheduling.core.service.EnhancedScheduleSolverService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AlgorithmSelectorTest {

    private AlgorithmSelector selector;
    private ScheduleProblem testProblem;
    private SchedulingConfig testConfig;

    @BeforeEach
    void setUp() {
        List<EnhancedScheduleSolverService> solvers = new ArrayList<>();
        solvers.add(new SimpleGreedyScheduleSolverService());
        solvers.add(new GeneticAlgorithmScheduleSolver());
        solvers.add(new SimulatedAnnealingScheduleSolver());
        
        selector = new AlgorithmSelector(solvers);
        
        List<Teacher> teachers = new ArrayList<>();
        teachers.add(new Teacher(1L, "张老师", "计算机学院", "教授"));
        teachers.add(new Teacher(2L, "李老师", "计算机学院", "副教授"));
        
        List<ClassGroup> classGroups = new ArrayList<>();
        classGroups.add(new ClassGroup(1L, "计科2201", "计算机科学与技术", 2022));
        classGroups.add(new ClassGroup(2L, "软工2201", "软件工程", 2022));
        
        List<Room> rooms = new ArrayList<>();
        rooms.add(new Room(1L, "A101", "主校区", 60, true));
        rooms.add(new Room(2L, "A102", "主校区", 50, false));
        
        List<Timeslot> timeslots = new ArrayList<>();
        for (int day = 1; day <= 5; day++) {
            for (int period = 1; period <= 5; period++) {
                timeslots.add(new Timeslot(day, period));
            }
        }
        
        List<Course> courses = new ArrayList<>();
        courses.add(new Course(1L, "数据结构", 2, 45, true, 1L, 1L));
        courses.add(new Course(2L, "操作系统", 2, 45, true, 1L, 1L));
        
        testProblem = new ScheduleProblem(teachers, classGroups, rooms, timeslots, courses);
        testConfig = SchedulingConfig.defaultConfig();
    }

    @Test
    @DisplayName("Should list available algorithms")
    void testGetAvailableAlgorithms() {
        List<AlgorithmSelector.AlgorithmInfo> algorithms = selector.getAvailableAlgorithms();
        
        assertNotNull(algorithms);
        assertFalse(algorithms.isEmpty());
        assertTrue(algorithms.size() >= 3);
    }

    @Test
    @DisplayName("Should solve with default algorithm")
    void testSolveWithDefault() {
        EnhancedScheduleResult result = selector.solveWithDefault("2026-Spring", testProblem, testConfig);
        
        assertNotNull(result);
        assertNotNull(result.assignments());
    }

    @Test
    @DisplayName("Should solve with specified algorithm")
    void testSolveWithSpecifiedAlgorithm() {
        EnhancedScheduleResult result = selector.solve("2026-Spring", testProblem, testConfig, "GENETIC_ALGORITHM");
        
        assertNotNull(result);
        assertEquals("GENETIC_ALGORITHM", result.algorithmUsed());
    }

    @Test
    @DisplayName("Should compare multiple algorithms")
    void testCompareAlgorithms() {
        List<String> algorithmTypes = List.of("GREEDY", "GENETIC_ALGORITHM");
        
        AlgorithmSelector.AlgorithmComparisonResult comparison = 
            selector.compareAlgorithms("2026-Spring", testProblem, testConfig, algorithmTypes);
        
        assertNotNull(comparison);
        assertEquals("2026-Spring", comparison.semesterId());
        assertEquals(2, comparison.results().size());
        assertNotNull(comparison.bestResult());
    }

    @Test
    @DisplayName("Should set and get default algorithm")
    void testSetDefaultAlgorithm() {
        selector.setDefaultAlgorithm("GENETIC_ALGORITHM");
        assertEquals("GENETIC_ALGORITHM", selector.getDefaultAlgorithm());
    }

    @Test
    @DisplayName("Should set gray release ratio")
    void testSetGrayReleaseRatio() {
        selector.setGrayReleaseRatio(0.5);
        assertEquals(0.5, selector.getGrayReleaseRatio());
        
        selector.setGrayReleaseRatio(1.5);
        assertEquals(1.0, selector.getGrayReleaseRatio());
        
        selector.setGrayReleaseRatio(-0.5);
        assertEquals(0.0, selector.getGrayReleaseRatio());
    }

    @Test
    @DisplayName("Should generate comparison summary")
    void testComparisonSummary() {
        List<String> algorithmTypes = List.of("GREEDY", "GENETIC_ALGORITHM");
        
        AlgorithmSelector.AlgorithmComparisonResult comparison = 
            selector.compareAlgorithms("2026-Spring", testProblem, testConfig, algorithmTypes);
        
        var summary = comparison.toSummary();
        
        assertNotNull(summary);
        assertEquals("2026-Spring", summary.get("semesterId"));
        assertNotNull(summary.get("algorithms"));
        assertNotNull(summary.get("recommendedAlgorithm"));
    }
}
