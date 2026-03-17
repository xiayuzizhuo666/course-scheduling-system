package com.ics.edu.scheduling.infrastructure.service;

import com.ics.edu.scheduling.core.domain.ClassGroup;
import com.ics.edu.scheduling.core.domain.Course;
import com.ics.edu.scheduling.core.domain.LessonAssignment;
import com.ics.edu.scheduling.core.domain.Room;
import com.ics.edu.scheduling.core.domain.Teacher;
import com.ics.edu.scheduling.core.domain.Timeslot;
import java.util.List;

public interface PersistentRepository {
    
    List<Teacher> findAllTeachers();
    
    Teacher findTeacherById(Long id);
    
    Teacher saveTeacher(Teacher teacher);
    
    void deleteTeacher(Long id);
    
    List<Room> findAllRooms();
    
    Room findRoomById(Long id);
    
    Room saveRoom(Room room);
    
    void deleteRoom(Long id);
    
    List<ClassGroup> findAllClassGroups();
    
    ClassGroup findClassGroupById(Long id);
    
    ClassGroup saveClassGroup(ClassGroup classGroup);
    
    void deleteClassGroup(Long id);
    
    List<Course> findAllCourses();
    
    Course findCourseById(Long id);
    
    Course saveCourse(Course course);
    
    void deleteCourse(Long id);
    
    List<LessonAssignment> findAssignmentsBySemesterId(String semesterId);
    
    LessonAssignment saveAssignment(LessonAssignment assignment);
    
    void deleteAssignment(Long id);
    
    void deleteAssignmentsBySemesterId(String semesterId);
    
    List<Timeslot> findDefaultTimeslots();
    
    boolean existsCourseByTeacherId(Long teacherId);
    
    boolean existsCourseByClassGroupId(Long classGroupId);
    
    boolean existsRoomByCode(String code);
    
    boolean existsRoomByCodeAndIdNot(String code, Long id);
}
