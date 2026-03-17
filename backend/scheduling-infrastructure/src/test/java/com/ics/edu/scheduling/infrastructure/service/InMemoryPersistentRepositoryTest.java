package com.ics.edu.scheduling.infrastructure.service;

import com.ics.edu.scheduling.core.domain.ClassGroup;
import com.ics.edu.scheduling.core.domain.Course;
import com.ics.edu.scheduling.core.domain.LessonAssignment;
import com.ics.edu.scheduling.core.domain.Room;
import com.ics.edu.scheduling.core.domain.Teacher;
import com.ics.edu.scheduling.core.domain.Timeslot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryPersistentRepositoryTest {

    private InMemoryPersistentRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryPersistentRepository();
    }

    @Test
    @DisplayName("Should return initial teachers")
    void testFindAllTeachers() {
        List<Teacher> teachers = repository.findAllTeachers();
        assertNotNull(teachers);
        assertFalse(teachers.isEmpty());
        assertEquals(2, teachers.size());
    }

    @Test
    @DisplayName("Should create new teacher")
    void testSaveTeacher() {
        Teacher teacher = new Teacher(null, "王老师", "数学学院", "教授");
        Teacher saved = repository.saveTeacher(teacher);
        
        assertNotNull(saved.id());
        assertEquals("王老师", saved.name());
        assertEquals("数学学院", saved.department());
        assertEquals("教授", saved.title());
    }

    @Test
    @DisplayName("Should update existing teacher")
    void testUpdateTeacher() {
        Teacher teacher = new Teacher(null, "测试老师", "测试学院", "讲师");
        Teacher saved = repository.saveTeacher(teacher);
        
        Teacher updated = new Teacher(saved.id(), "更新老师", "更新学院", "副教授");
        Teacher result = repository.saveTeacher(updated);
        
        assertEquals(saved.id(), result.id());
        assertEquals("更新老师", result.name());
        assertEquals("更新学院", result.department());
        assertEquals("副教授", result.title());
    }

    @Test
    @DisplayName("Should delete teacher")
    void testDeleteTeacher() {
        Teacher teacher = new Teacher(null, "待删除老师", "测试学院", "讲师");
        Teacher saved = repository.saveTeacher(teacher);
        
        repository.deleteTeacher(saved.id());
        
        List<Teacher> teachers = repository.findAllTeachers();
        assertFalse(teachers.stream().anyMatch(t -> t.id().equals(saved.id())));
    }

    @Test
    @DisplayName("Should find teacher by id")
    void testFindTeacherById() {
        Teacher teacher = repository.findTeacherById(1L);
        assertNotNull(teacher);
        assertEquals("张老师", teacher.name());
    }

    @Test
    @DisplayName("Should return initial rooms")
    void testFindAllRooms() {
        List<Room> rooms = repository.findAllRooms();
        assertNotNull(rooms);
        assertFalse(rooms.isEmpty());
        assertEquals(2, rooms.size());
    }

    @Test
    @DisplayName("Should create new room")
    void testSaveRoom() {
        Room room = new Room(null, "B201", "分校区", 80, true);
        Room saved = repository.saveRoom(room);
        
        assertNotNull(saved.id());
        assertEquals("B201", saved.code());
        assertEquals("分校区", saved.campus());
        assertEquals(80, saved.capacity());
        assertTrue(saved.multimedia());
    }

    @Test
    @DisplayName("Should check room code existence")
    void testExistsRoomByCode() {
        assertTrue(repository.existsRoomByCode("A101"));
        assertFalse(repository.existsRoomByCode("X999"));
    }

    @Test
    @DisplayName("Should return initial class groups")
    void testFindAllClassGroups() {
        List<ClassGroup> classGroups = repository.findAllClassGroups();
        assertNotNull(classGroups);
        assertFalse(classGroups.isEmpty());
        assertEquals(2, classGroups.size());
    }

    @Test
    @DisplayName("Should create new class group")
    void testSaveClassGroup() {
        ClassGroup classGroup = new ClassGroup(null, "计科2301", "计算机科学与技术", 2023);
        ClassGroup saved = repository.saveClassGroup(classGroup);
        
        assertNotNull(saved.id());
        assertEquals("计科2301", saved.name());
        assertEquals("计算机科学与技术", saved.major());
        assertEquals(2023, saved.grade());
    }

    @Test
    @DisplayName("Should return initial courses")
    void testFindAllCourses() {
        List<Course> courses = repository.findAllCourses();
        assertNotNull(courses);
        assertFalse(courses.isEmpty());
        assertEquals(3, courses.size());
    }

    @Test
    @DisplayName("Should create new course")
    void testSaveCourse() {
        Course course = new Course(null, "数据库原理", 3, 50, true, 1L, 1L);
        Course saved = repository.saveCourse(course);
        
        assertNotNull(saved.id());
        assertEquals("数据库原理", saved.name());
        assertEquals(3, saved.weeklyHours());
        assertEquals(50, saved.studentCount());
        assertTrue(saved.requireMultimedia());
    }

    @Test
    @DisplayName("Should check course by teacher id")
    void testExistsCourseByTeacherId() {
        assertTrue(repository.existsCourseByTeacherId(1L));
        assertFalse(repository.existsCourseByTeacherId(999L));
    }

    @Test
    @DisplayName("Should save and find assignments by semester")
    void testSaveAndFindAssignments() {
        LessonAssignment assignment = new LessonAssignment(
            null, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2026-Spring");
        
        LessonAssignment saved = repository.saveAssignment(assignment);
        assertNotNull(saved.assignmentId());
        
        List<LessonAssignment> assignments = repository.findAssignmentsBySemesterId("2026-Spring");
        assertFalse(assignments.isEmpty());
        assertEquals(1, assignments.size());
    }

    @Test
    @DisplayName("Should delete assignments by semester")
    void testDeleteAssignmentsBySemester() {
        LessonAssignment assignment = new LessonAssignment(
            null, 1L, "数据结构", 1L, 1L, 1L, "A101", 1, 1, "2026-Summer");
        repository.saveAssignment(assignment);
        
        repository.deleteAssignmentsBySemesterId("2026-Summer");
        
        List<LessonAssignment> assignments = repository.findAssignmentsBySemesterId("2026-Summer");
        assertTrue(assignments.isEmpty());
    }

    @Test
    @DisplayName("Should return default timeslots")
    void testFindDefaultTimeslots() {
        List<Timeslot> timeslots = repository.findDefaultTimeslots();
        assertNotNull(timeslots);
        assertEquals(25, timeslots.size()); // 5 days * 5 periods
    }
}
