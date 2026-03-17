package com.ics.edu.scheduling.core.service.impl;

import com.ics.edu.scheduling.core.domain.ClassGroup;
import com.ics.edu.scheduling.core.domain.Course;
import com.ics.edu.scheduling.core.domain.LessonAssignment;
import com.ics.edu.scheduling.core.domain.Room;
import com.ics.edu.scheduling.core.domain.Teacher;
import com.ics.edu.scheduling.core.domain.Timeslot;
import com.ics.edu.scheduling.core.model.QualityIssue;
import com.ics.edu.scheduling.core.model.ScheduleProblem;
import com.ics.edu.scheduling.core.model.ScheduleQualityReport;
import com.ics.edu.scheduling.core.model.TeacherPreference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DefaultScheduleQualityEvaluatorTest {

    private DefaultScheduleQualityEvaluator evaluator;
    private ScheduleProblem problem;
    private List<Teacher> teachers;
    private List<Room> rooms;
    private List<ClassGroup> classGroups;
    private List<Course> courses;
    private List<Timeslot> timeslots;

    @BeforeEach
    void setUp() {
        evaluator = new DefaultScheduleQualityEvaluator();
        
        teachers = List.of(
            new Teacher(1L, "张老师", "计算机学院", "副教授"),
            new Teacher(2L, "李老师", "计算机学院", "讲师"),
            new Teacher(3L, "王老师", "数学学院", "教授")
        );
        
        rooms = List.of(
            new Room(1L, "A101", "主校区", 60, true),
            new Room(2L, "A102", "主校区", 40, false),
            new Room(3L, "B201", "分校区", 50, true)
        );
        
        classGroups = List.of(
            new ClassGroup(1L, "计算机2401", "计算机科学与技术", 2024),
            new ClassGroup(2L, "软件2401", "软件工程", 2024),
            new ClassGroup(3L, "数学2401", "数学与应用数学", 2024)
        );
        
        courses = List.of(
            new Course(1L, "数据结构", 2, 45, true, 1L, 1L),
            new Course(2L, "操作系统", 2, 45, true, 1L, 1L),
            new Course(3L, "软件工程导论", 2, 38, false, 2L, 2L)
        );
        
        timeslots = createDefaultTimeslots();
        
        problem = new ScheduleProblem(teachers, classGroups, rooms, timeslots, courses);
    }

    private List<Timeslot> createDefaultTimeslots() {
        List<Timeslot> slots = new ArrayList<>();
        for (int day = 1; day <= 5; day++) {
            for (int period = 1; period <= 6; period++) {
                slots.add(new Timeslot(day, period));
            }
        }
        return slots;
    }

    @Nested
    @DisplayName("evaluate() 方法测试")
    class EvaluateTests {

        @Test
        @DisplayName("空排课列表应返回合规率1.0")
        void emptyAssignments_shouldReturnPerfectCompliance() {
            ScheduleQualityReport report = evaluator.evaluate(
                "2024-1", "GREEDY",
                Collections.emptyList(),
                problem,
                Collections.emptyList(),
                100L,
                Collections.emptyMap()
            );

            assertEquals(1.0, report.complianceRate());
            assertEquals(1.0, report.teacherSatisfactionScore());
            assertEquals(1.0, report.distributionBalanceIndex());
            assertEquals(0, report.hardConflictCount());
            assertEquals(0, report.softConflictCount());
        }

        @Test
        @DisplayName("无冲突排课应返回高质量报告")
        void noConflictAssignments_shouldReturnHighQualityReport() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1"),
                new LessonAssignment(2L, 1L, "数据结构", 1L, 1L, 1L, "A101", 2, 1, "2024-1"),
                new LessonAssignment(3L, 2L, "操作系统", 1L, 1L, 1L, "A101", 1, 3, "2024-1"),
                new LessonAssignment(4L, 2L, "操作系统", 1L, 1L, 1L, "A101", 2, 3, "2024-1"),
                new LessonAssignment(5L, 3L, "软件工程导论", 2L, 2L, 2L, "A102", 3, 1, "2024-1"),
                new LessonAssignment(6L, 3L, "软件工程导论", 2L, 2L, 2L, "A102", 4, 1, "2024-1")
            );

            ScheduleQualityReport report = evaluator.evaluate(
                "2024-1", "GENETIC",
                assignments,
                problem,
                Collections.emptyList(),
                500L,
                Map.of("iterations", 100)
            );

            assertEquals(1.0, report.complianceRate());
            assertEquals(0, report.hardConflictCount());
            assertTrue(report.overallScore() > 0);
            assertEquals(6, report.totalAssignments());
        }

        @Test
        @DisplayName("存在冲突的排课应正确计算冲突数")
        void conflictAssignments_shouldCountConflicts() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1"),
                new LessonAssignment(2L, 2L, "操作系统", 1L, 1L, 1L, "A101", 1, 1, "2024-1")
            );

            ScheduleQualityReport report = evaluator.evaluate(
                "2024-1", "GREEDY",
                assignments,
                problem,
                Collections.emptyList(),
                100L,
                Collections.emptyMap()
            );

            assertTrue(report.hardConflictCount() >= 2);
            assertTrue(report.complianceRate() < 1.0);
        }
    }

    @Nested
    @DisplayName("calculateComplianceRate() 方法测试")
    class ComplianceRateTests {

        @Test
        @DisplayName("空列表返回100%合规率")
        void emptyList_returnsOne() {
            double rate = evaluator.calculateComplianceRate(Collections.emptyList(), problem);
            assertEquals(1.0, rate);
        }

        @Test
        @DisplayName("无冲突返回100%合规率")
        void noConflicts_returnsOne() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1"),
                new LessonAssignment(2L, 2L, "操作系统", 1L, 1L, 1L, "A101", 1, 2, "2024-1")
            );

            double rate = evaluator.calculateComplianceRate(assignments, problem);
            assertEquals(1.0, rate);
        }

        @Test
        @DisplayName("有冲突返回低于100%合规率")
        void withConflicts_returnsLowerRate() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1"),
                new LessonAssignment(2L, 2L, "操作系统", 1L, 1L, 1L, "A101", 1, 1, "2024-1")
            );

            double rate = evaluator.calculateComplianceRate(assignments, problem);
            assertTrue(rate < 1.0, "Compliance rate should be less than 1.0 when conflicts exist");
        }
    }

    @Nested
    @DisplayName("calculateTeacherSatisfaction() 方法测试")
    class TeacherSatisfactionTests {

        @Test
        @DisplayName("无偏好设置返回100%满意度")
        void noPreferences_returnsOne() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1")
            );

            double satisfaction = evaluator.calculateTeacherSatisfaction(assignments, Collections.emptyList());
            assertEquals(1.0, satisfaction);
        }

        @Test
        @DisplayName("null偏好返回100%满意度")
        void nullPreferences_returnsOne() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1")
            );

            double satisfaction = evaluator.calculateTeacherSatisfaction(assignments, null);
            assertEquals(1.0, satisfaction);
        }
    }

    @Nested
    @DisplayName("calculateDistributionBalance() 方法测试")
    class DistributionBalanceTests {

        @Test
        @DisplayName("空列表返回100%均衡性")
        void emptyList_returnsOne() {
            double balance = evaluator.calculateDistributionBalance(Collections.emptyList());
            assertEquals(1.0, balance);
        }

        @Test
        @DisplayName("均匀分布返回高均衡性")
        void evenDistribution_returnsHighBalance() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1"),
                new LessonAssignment(2L, 1L, "数据结构", 1L, 1L, 1L, "A101", 2, 1, "2024-1"),
                new LessonAssignment(3L, 2L, "操作系统", 1L, 1L, 1L, "A101", 3, 1, "2024-1"),
                new LessonAssignment(4L, 2L, "操作系统", 1L, 1L, 1L, "A101", 4, 1, "2024-1"),
                new LessonAssignment(5L, 3L, "软件工程", 2L, 2L, 2L, "A102", 5, 1, "2024-1")
            );

            double balance = evaluator.calculateDistributionBalance(assignments);
            assertTrue(balance > 0.5);
        }

        @Test
        @DisplayName("集中分布返回低均衡性")
        void concentratedDistribution_returnsLowBalance() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1"),
                new LessonAssignment(2L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 2, "2024-1"),
                new LessonAssignment(3L, 2L, "操作系统", 1L, 1L, 1L, "A101", 1, 3, "2024-1"),
                new LessonAssignment(4L, 2L, "操作系统", 1L, 1L, 1L, "A101", 1, 4, "2024-1"),
                new LessonAssignment(5L, 3L, "软件工程", 2L, 2L, 2L, "A102", 1, 5, "2024-1")
            );

            double balance = evaluator.calculateDistributionBalance(assignments);
            assertTrue(balance < 0.5);
        }
    }

    @Nested
    @DisplayName("calculateRoomUtilization() 方法测试")
    class RoomUtilizationTests {

        @Test
        @DisplayName("空房间列表返回100%利用率")
        void emptyRooms_returnsOne() {
            ScheduleProblem emptyRoomProblem = new ScheduleProblem(
                teachers, classGroups, Collections.emptyList(), timeslots, courses
            );
            
            double utilization = evaluator.calculateRoomUtilization(Collections.emptyList(), emptyRoomProblem);
            assertEquals(1.0, utilization);
        }

        @Test
        @DisplayName("无排课返回0%利用率")
        void noAssignments_returnsZero() {
            double utilization = evaluator.calculateRoomUtilization(Collections.emptyList(), problem);
            assertEquals(0.0, utilization);
        }

        @Test
        @DisplayName("部分利用返回正确利用率")
        void partialUtilization_returnsCorrectRate() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1"),
                new LessonAssignment(2L, 2L, "操作系统", 1L, 1L, 1L, "A101", 1, 2, "2024-1")
            );

            double utilization = evaluator.calculateRoomUtilization(assignments, problem);
            assertTrue(utilization > 0);
            assertTrue(utilization < 1);
        }
    }

    @Nested
    @DisplayName("identifyIssues() 方法测试")
    class IdentifyIssuesTests {

        @Test
        @DisplayName("无冲突返回空问题列表")
        void noConflicts_returnsEmptyList() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1"),
                new LessonAssignment(2L, 2L, "操作系统", 2L, 2L, 2L, "A102", 1, 2, "2024-1")
            );

            List<QualityIssue> issues = evaluator.identifyIssues(assignments, problem, Collections.emptyList());
            assertTrue(issues.isEmpty());
        }

        @Test
        @DisplayName("教室冲突应被识别")
        void roomConflict_shouldBeIdentified() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1"),
                new LessonAssignment(2L, 2L, "操作系统", 2L, 2L, 1L, "A101", 1, 1, "2024-1")
            );

            List<QualityIssue> issues = evaluator.identifyIssues(assignments, problem, Collections.emptyList());
            
            assertTrue(issues.stream().anyMatch(i -> i.relatedEntityType() != null && i.relatedEntityType().contains("ROOM")));
            assertTrue(issues.stream().anyMatch(i -> i.description().contains("教室冲突")));
        }

        @Test
        @DisplayName("教师冲突应被识别")
        void teacherConflict_shouldBeIdentified() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1"),
                new LessonAssignment(2L, 2L, "操作系统", 1L, 2L, 2L, "A102", 1, 1, "2024-1")
            );

            List<QualityIssue> issues = evaluator.identifyIssues(assignments, problem, Collections.emptyList());
            
            assertTrue(issues.stream().anyMatch(i -> i.relatedEntityType() != null && i.relatedEntityType().contains("TEACHER")));
            assertTrue(issues.stream().anyMatch(i -> i.description().contains("教师冲突")));
        }

        @Test
        @DisplayName("班级冲突应被识别")
        void classConflict_shouldBeIdentified() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1"),
                new LessonAssignment(2L, 2L, "操作系统", 2L, 1L, 2L, "A102", 1, 1, "2024-1")
            );

            List<QualityIssue> issues = evaluator.identifyIssues(assignments, problem, Collections.emptyList());
            
            assertTrue(issues.stream().anyMatch(i -> i.relatedEntityType() != null && i.relatedEntityType().contains("CLASS")));
            assertTrue(issues.stream().anyMatch(i -> i.description().contains("班级冲突")));
        }

        @Test
        @DisplayName("课程集中问题应被识别")
        void concentratedCourse_shouldBeIdentified() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1"),
                new LessonAssignment(2L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 2, "2024-1")
            );

            List<QualityIssue> issues = evaluator.identifyIssues(assignments, problem, Collections.emptyList());
            
            assertTrue(issues.stream().anyMatch(i -> i.relatedEntityType() != null && i.relatedEntityType().contains("COURSE")));
            assertTrue(issues.stream().anyMatch(i -> i.description().contains("课程集中")));
        }
    }

    @Nested
    @DisplayName("calculateOverallScore() 方法测试")
    class OverallScoreTests {

        @Test
        @DisplayName("空排课应返回正分")
        void emptyAssignments_returnsPositiveScore() {
            double score = evaluator.calculateOverallScore(
                Collections.emptyList(), problem, Collections.emptyList()
            );
            
            assertTrue(score > 0);
            assertTrue(score <= 100);
        }

        @Test
        @DisplayName("冲突应扣分")
        void conflicts_shouldReduceScore() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1"),
                new LessonAssignment(2L, 2L, "操作系统", 1L, 1L, 1L, "A101", 1, 1, "2024-1")
            );

            double score = evaluator.calculateOverallScore(assignments, problem, Collections.emptyList());
            
            assertTrue(score < 100);
        }

        @Test
        @DisplayName("分数应在0-100范围内")
        void score_shouldBeInValidRange() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1")
            );

            double score = evaluator.calculateOverallScore(assignments, problem, Collections.emptyList());
            
            assertTrue(score >= 0);
            assertTrue(score <= 100);
        }
    }

    @Nested
    @DisplayName("estimateManualAdjustments() 方法测试")
    class ManualAdjustmentsTests {

        @Test
        @DisplayName("无冲突无调整")
        void noConflicts_noAdjustments() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1"),
                new LessonAssignment(2L, 1L, "数据结构", 1L, 1L, 1L, "A101", 3, 1, "2024-1")
            );

            int adjustments = evaluator.estimateManualAdjustments(assignments, problem);
            assertEquals(0, adjustments);
        }

        @Test
        @DisplayName("冲突增加调整数")
        void conflicts_increaseAdjustments() {
            List<LessonAssignment> assignments = List.of(
                new LessonAssignment(1L, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2024-1"),
                new LessonAssignment(2L, 2L, "操作系统", 1L, 1L, 1L, "A101", 1, 1, "2024-1")
            );

            int adjustments = evaluator.estimateManualAdjustments(assignments, problem);
            assertTrue(adjustments > 0);
        }
    }
}
