package com.ics.edu.scheduling.infrastructure.repository;

import com.ics.edu.scheduling.core.domain.ClassGroup;
import com.ics.edu.scheduling.core.domain.Course;
import com.ics.edu.scheduling.core.domain.LessonAssignment;
import com.ics.edu.scheduling.core.domain.Room;
import com.ics.edu.scheduling.core.domain.Teacher;
import com.ics.edu.scheduling.core.domain.Timeslot;
import com.ics.edu.scheduling.infrastructure.service.PersistentRepository;
import java.util.List;

public class InMemoryBaseDataRepository {
    
    private final PersistentRepository persistentRepository;
    
    public InMemoryBaseDataRepository(PersistentRepository persistentRepository) {
        this.persistentRepository = persistentRepository;
    }
    
    public List<Teacher> teachers() {
        return persistentRepository.findAllTeachers();
    }
    
    public List<Room> rooms() {
        return persistentRepository.findAllRooms();
    }
    
    public List<ClassGroup> classGroups() {
        return persistentRepository.findAllClassGroups();
    }
    
    public List<Course> courses() {
        return persistentRepository.findAllCourses();
    }
    
    public List<Timeslot> defaultTimeslots() {
        return persistentRepository.findDefaultTimeslots();
    }
    
    public Teacher createTeacher(String name, String department, String title) {
        Teacher teacher = new Teacher(null, name, department, title);
        return persistentRepository.saveTeacher(teacher);
    }
    
    public Teacher updateTeacher(Long id, String name, String department, String title) {
        Teacher teacher = new Teacher(id, name, department, title);
        return persistentRepository.saveTeacher(teacher);
    }
    
    public void deleteTeacher(Long id) {
        persistentRepository.deleteTeacher(id);
    }
    
    public Teacher findTeacher(Long id) {
        return persistentRepository.findTeacherById(id);
    }
    
    public Room createRoom(String code, String campus, Integer capacity, Boolean multimedia) {
        Room room = new Room(null, code, campus, capacity, multimedia);
        return persistentRepository.saveRoom(room);
    }
    
    public Room updateRoom(Long id, String code, String campus, Integer capacity, Boolean multimedia) {
        Room room = new Room(id, code, campus, capacity, multimedia);
        return persistentRepository.saveRoom(room);
    }
    
    public void deleteRoom(Long id) {
        persistentRepository.deleteRoom(id);
    }
    
    public Room findRoom(Long id) {
        return persistentRepository.findRoomById(id);
    }
    
    public ClassGroup createClassGroup(String name, String major, Integer grade) {
        ClassGroup classGroup = new ClassGroup(null, name, major, grade);
        return persistentRepository.saveClassGroup(classGroup);
    }
    
    public ClassGroup updateClassGroup(Long id, String name, String major, Integer grade) {
        ClassGroup classGroup = new ClassGroup(id, name, major, grade);
        return persistentRepository.saveClassGroup(classGroup);
    }
    
    public void deleteClassGroup(Long id) {
        persistentRepository.deleteClassGroup(id);
    }
    
    public ClassGroup findClassGroup(Long id) {
        return persistentRepository.findClassGroupById(id);
    }
    
    public Course createCourse(String name, Integer weeklyHours, Integer studentCount, 
                               Boolean requireMultimedia, Long teacherId, Long classGroupId) {
        Course course = new Course(null, name, weeklyHours, studentCount, 
                                   requireMultimedia, teacherId, classGroupId);
        return persistentRepository.saveCourse(course);
    }
    
    public Course updateCourse(Long id, String name, Integer weeklyHours, Integer studentCount,
                               Boolean requireMultimedia, Long teacherId, Long classGroupId) {
        Course course = new Course(id, name, weeklyHours, studentCount, 
                                   requireMultimedia, teacherId, classGroupId);
        return persistentRepository.saveCourse(course);
    }
    
    public void deleteCourse(Long id) {
        persistentRepository.deleteCourse(id);
    }
    
    public Course findCourse(Long id) {
        return persistentRepository.findCourseById(id);
    }
    
    public boolean existsCourseByTeacherId(Long teacherId) {
        return persistentRepository.existsCourseByTeacherId(teacherId);
    }
    
    public boolean existsCourseByClassGroupId(Long classGroupId) {
        return persistentRepository.existsCourseByClassGroupId(classGroupId);
    }
    
    public boolean existsRoomByCode(String code) {
        return persistentRepository.existsRoomByCode(code);
    }
    
    public boolean existsRoomByCodeAndIdNot(String code, Long id) {
        return persistentRepository.existsRoomByCodeAndIdNot(code, id);
    }
}
