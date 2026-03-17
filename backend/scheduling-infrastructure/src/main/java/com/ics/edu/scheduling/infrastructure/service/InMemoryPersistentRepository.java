package com.ics.edu.scheduling.infrastructure.service;

import com.ics.edu.scheduling.common.exception.BusinessException;
import com.ics.edu.scheduling.core.domain.ClassGroup;
import com.ics.edu.scheduling.core.domain.Course;
import com.ics.edu.scheduling.core.domain.LessonAssignment;
import com.ics.edu.scheduling.core.domain.Room;
import com.ics.edu.scheduling.core.domain.Teacher;
import com.ics.edu.scheduling.core.domain.Timeslot;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

public class InMemoryPersistentRepository implements PersistentRepository {
    
    private final List<Teacher> teachers = new CopyOnWriteArrayList<>();
    private final List<ClassGroup> classGroups = new CopyOnWriteArrayList<>();
    private final List<Room> rooms = new CopyOnWriteArrayList<>();
    private final List<Course> courses = new CopyOnWriteArrayList<>();
    private final ConcurrentHashMap<String, List<LessonAssignment>> assignmentsBySemester = new ConcurrentHashMap<>();
    
    private final AtomicLong teacherSeq = new AtomicLong(100);
    private final AtomicLong roomSeq = new AtomicLong(100);
    private final AtomicLong classGroupSeq = new AtomicLong(100);
    private final AtomicLong courseSeq = new AtomicLong(100);
    private final AtomicLong assignmentSeq = new AtomicLong(100);
    
    public InMemoryPersistentRepository() {
        teachers.add(new Teacher(1L, "张老师", "计算机学院", "副教授"));
        teachers.add(new Teacher(2L, "李老师", "计算机学院", "讲师"));
        
        classGroups.add(new ClassGroup(1L, "计科2201", "计算机科学与技术", 2022));
        classGroups.add(new ClassGroup(2L, "软工2201", "软件工程", 2022));
        
        rooms.add(new Room(1L, "A101", "主校区", 60, true));
        rooms.add(new Room(2L, "A102", "主校区", 40, false));
        
        courses.add(new Course(1L, "数据结构", 2, 45, true, 1L, 1L));
        courses.add(new Course(2L, "操作系统", 2, 45, true, 1L, 1L));
        courses.add(new Course(3L, "软件工程导论", 2, 38, false, 2L, 2L));
    }
    
    @Override
    public List<Teacher> findAllTeachers() {
        return new ArrayList<>(teachers);
    }
    
    @Override
    public Teacher findTeacherById(Long id) {
        return teachers.stream()
            .filter(t -> t.id().equals(id))
            .findFirst()
            .orElseThrow(() -> new BusinessException(404, "教师不存在"));
    }
    
    @Override
    public Teacher saveTeacher(Teacher teacher) {
        if (teacher.id() == null) {
            Teacher newTeacher = new Teacher(teacherSeq.incrementAndGet(), teacher.name(), 
                                              teacher.department(), teacher.title());
            teachers.add(newTeacher);
            return newTeacher;
        } else {
            Teacher existing = findTeacherById(teacher.id());
            teachers.remove(existing);
            Teacher updated = new Teacher(existing.id(), teacher.name(), 
                                          teacher.department(), teacher.title());
            teachers.add(updated);
            return updated;
        }
    }
    
    @Override
    public void deleteTeacher(Long id) {
        teachers.removeIf(t -> t.id().equals(id));
    }
    
    @Override
    public List<Room> findAllRooms() {
        return new ArrayList<>(rooms);
    }
    
    @Override
    public Room findRoomById(Long id) {
        return rooms.stream()
            .filter(r -> r.id().equals(id))
            .findFirst()
            .orElseThrow(() -> new BusinessException(404, "教室不存在"));
    }
    
    @Override
    public Room saveRoom(Room room) {
        if (room.id() == null) {
            Room newRoom = new Room(roomSeq.incrementAndGet(), room.code(), 
                                    room.campus(), room.capacity(), room.multimedia());
            rooms.add(newRoom);
            return newRoom;
        } else {
            Room existing = findRoomById(room.id());
            rooms.remove(existing);
            Room updated = new Room(existing.id(), room.code(), room.campus(), 
                                    room.capacity(), room.multimedia());
            rooms.add(updated);
            return updated;
        }
    }
    
    @Override
    public void deleteRoom(Long id) {
        rooms.removeIf(r -> r.id().equals(id));
    }
    
    @Override
    public List<ClassGroup> findAllClassGroups() {
        return new ArrayList<>(classGroups);
    }
    
    @Override
    public ClassGroup findClassGroupById(Long id) {
        return classGroups.stream()
            .filter(c -> c.id().equals(id))
            .findFirst()
            .orElseThrow(() -> new BusinessException(404, "班级不存在"));
    }
    
    @Override
    public ClassGroup saveClassGroup(ClassGroup classGroup) {
        if (classGroup.id() == null) {
            ClassGroup newClassGroup = new ClassGroup(classGroupSeq.incrementAndGet(), 
                                                       classGroup.name(), classGroup.major(), classGroup.grade());
            classGroups.add(newClassGroup);
            return newClassGroup;
        } else {
            ClassGroup existing = findClassGroupById(classGroup.id());
            classGroups.remove(existing);
            ClassGroup updated = new ClassGroup(existing.id(), classGroup.name(), 
                                                classGroup.major(), classGroup.grade());
            classGroups.add(updated);
            return updated;
        }
    }
    
    @Override
    public void deleteClassGroup(Long id) {
        classGroups.removeIf(c -> c.id().equals(id));
    }
    
    @Override
    public List<Course> findAllCourses() {
        return new ArrayList<>(courses);
    }
    
    @Override
    public Course findCourseById(Long id) {
        return courses.stream()
            .filter(c -> c.id().equals(id))
            .findFirst()
            .orElseThrow(() -> new BusinessException(404, "课程不存在"));
    }
    
    @Override
    public Course saveCourse(Course course) {
        if (course.id() == null) {
            findTeacherById(course.teacherId());
            findClassGroupById(course.classGroupId());
            Course newCourse = new Course(courseSeq.incrementAndGet(), course.name(),
                                          course.weeklyHours(), course.studentCount(),
                                          course.requireMultimedia(), course.teacherId(),
                                          course.classGroupId());
            courses.add(newCourse);
            return newCourse;
        } else {
            findTeacherById(course.teacherId());
            findClassGroupById(course.classGroupId());
            Course existing = findCourseById(course.id());
            courses.remove(existing);
            Course updated = new Course(existing.id(), course.name(), course.weeklyHours(),
                                        course.studentCount(), course.requireMultimedia(),
                                        course.teacherId(), course.classGroupId());
            courses.add(updated);
            return updated;
        }
    }
    
    @Override
    public void deleteCourse(Long id) {
        courses.removeIf(c -> c.id().equals(id));
    }
    
    @Override
    public List<LessonAssignment> findAssignmentsBySemesterId(String semesterId) {
        return new ArrayList<>(assignmentsBySemester.getOrDefault(semesterId, new ArrayList<>()));
    }
    
    @Override
    public LessonAssignment saveAssignment(LessonAssignment assignment) {
        String semesterId = assignment.semesterId() != null ? assignment.semesterId() : "default";
        List<LessonAssignment> assignments = assignmentsBySemester.computeIfAbsent(
            semesterId, k -> new CopyOnWriteArrayList<>());
        
        if (assignment.assignmentId() == null) {
            LessonAssignment newAssignment = new LessonAssignment(
                assignmentSeq.incrementAndGet(), assignment.courseId(), assignment.courseName(),
                assignment.teacherId(), assignment.classGroupId(), assignment.roomId(),
                assignment.roomCode(), assignment.dayOfWeek(), assignment.period(), semesterId);
            assignments.add(newAssignment);
            return newAssignment;
        } else {
            assignments.removeIf(a -> a.assignmentId().equals(assignment.assignmentId()));
            LessonAssignment updated = new LessonAssignment(
                assignment.assignmentId(), assignment.courseId(), assignment.courseName(),
                assignment.teacherId(), assignment.classGroupId(), assignment.roomId(),
                assignment.roomCode(), assignment.dayOfWeek(), assignment.period(), semesterId);
            assignments.add(updated);
            return updated;
        }
    }
    
    @Override
    public void deleteAssignment(Long id) {
        assignmentsBySemester.values().forEach(list -> list.removeIf(a -> a.assignmentId().equals(id)));
    }
    
    @Override
    public void deleteAssignmentsBySemesterId(String semesterId) {
        assignmentsBySemester.remove(semesterId);
    }
    
    @Override
    public List<Timeslot> findDefaultTimeslots() {
        List<Timeslot> slots = new ArrayList<>();
        IntStream.rangeClosed(1, 5).forEach(day -> 
            IntStream.rangeClosed(1, 5).forEach(period -> 
                slots.add(new Timeslot(day, period))));
        return slots;
    }
    
    @Override
    public boolean existsCourseByTeacherId(Long teacherId) {
        return courses.stream().anyMatch(c -> c.teacherId().equals(teacherId));
    }
    
    @Override
    public boolean existsCourseByClassGroupId(Long classGroupId) {
        return courses.stream().anyMatch(c -> c.classGroupId().equals(classGroupId));
    }
    
    @Override
    public boolean existsRoomByCode(String code) {
        return rooms.stream().anyMatch(r -> r.code().equalsIgnoreCase(code));
    }
    
    @Override
    public boolean existsRoomByCodeAndIdNot(String code, Long id) {
        return rooms.stream().anyMatch(r -> r.code().equalsIgnoreCase(code) && !r.id().equals(id));
    }
}
