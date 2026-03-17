package com.ics.edu.scheduling.infrastructure.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ics.edu.scheduling.common.exception.BusinessException;
import com.ics.edu.scheduling.core.domain.ClassGroup;
import com.ics.edu.scheduling.core.domain.Course;
import com.ics.edu.scheduling.core.domain.LessonAssignment;
import com.ics.edu.scheduling.core.domain.Room;
import com.ics.edu.scheduling.core.domain.Teacher;
import com.ics.edu.scheduling.core.domain.Timeslot;
import com.ics.edu.scheduling.infrastructure.entity.ClassGroupEntity;
import com.ics.edu.scheduling.infrastructure.entity.CourseEntity;
import com.ics.edu.scheduling.infrastructure.entity.DataHistoryEntity;
import com.ics.edu.scheduling.infrastructure.entity.DataHistoryEntity.EntityType;
import com.ics.edu.scheduling.infrastructure.entity.DataHistoryEntity.OperationType;
import com.ics.edu.scheduling.infrastructure.entity.RoomEntity;
import com.ics.edu.scheduling.infrastructure.entity.TeacherEntity;
import com.ics.edu.scheduling.infrastructure.entity.TimetableAssignmentEntity;
import com.ics.edu.scheduling.infrastructure.repository.ClassGroupJpaRepository;
import com.ics.edu.scheduling.infrastructure.repository.CourseJpaRepository;
import com.ics.edu.scheduling.infrastructure.repository.DataHistoryJpaRepository;
import com.ics.edu.scheduling.infrastructure.repository.RoomJpaRepository;
import com.ics.edu.scheduling.infrastructure.repository.TeacherJpaRepository;
import com.ics.edu.scheduling.infrastructure.repository.TimetableAssignmentJpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class JpaPersistentRepository implements PersistentRepository {
    
    private final TeacherJpaRepository teacherJpaRepository;
    private final RoomJpaRepository roomJpaRepository;
    private final ClassGroupJpaRepository classGroupJpaRepository;
    private final CourseJpaRepository courseJpaRepository;
    private final TimetableAssignmentJpaRepository assignmentJpaRepository;
    private final DataHistoryJpaRepository historyJpaRepository;
    private final ObjectMapper objectMapper;
    
    public JpaPersistentRepository(TeacherJpaRepository teacherJpaRepository,
                                    RoomJpaRepository roomJpaRepository,
                                    ClassGroupJpaRepository classGroupJpaRepository,
                                    CourseJpaRepository courseJpaRepository,
                                    TimetableAssignmentJpaRepository assignmentJpaRepository,
                                    DataHistoryJpaRepository historyJpaRepository) {
        this.teacherJpaRepository = teacherJpaRepository;
        this.roomJpaRepository = roomJpaRepository;
        this.classGroupJpaRepository = classGroupJpaRepository;
        this.courseJpaRepository = courseJpaRepository;
        this.assignmentJpaRepository = assignmentJpaRepository;
        this.historyJpaRepository = historyJpaRepository;
        this.objectMapper = new ObjectMapper();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Teacher> findAllTeachers() {
        return teacherJpaRepository.findAll().stream()
            .map(this::toTeacherDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Teacher findTeacherById(Long id) {
        return teacherJpaRepository.findById(id)
            .map(this::toTeacherDomain)
            .orElseThrow(() -> new BusinessException(404, "教师不存在"));
    }
    
    @Override
    public Teacher saveTeacher(Teacher teacher) {
        TeacherEntity entity;
        OperationType operationType;
        String oldValue = null;
        
        if (teacher.id() == null) {
            entity = new TeacherEntity();
            operationType = OperationType.CREATE;
        } else {
            entity = teacherJpaRepository.findById(teacher.id())
                .orElseThrow(() -> new BusinessException(404, "教师不存在"));
            oldValue = toJson(toTeacherDomain(entity));
            operationType = OperationType.UPDATE;
        }
        
        entity.setName(teacher.name());
        entity.setDepartment(teacher.department());
        entity.setTitle(teacher.title());
        entity.setUpdatedAt(LocalDateTime.now());
        
        TeacherEntity saved = teacherJpaRepository.save(entity);
        Teacher result = toTeacherDomain(saved);
        
        saveHistory(EntityType.TEACHER, saved.getId(), operationType, oldValue, toJson(result));
        
        return result;
    }
    
    @Override
    public void deleteTeacher(Long id) {
        TeacherEntity entity = teacherJpaRepository.findById(id)
            .orElseThrow(() -> new BusinessException(404, "教师不存在"));
        
        String oldValue = toJson(toTeacherDomain(entity));
        teacherJpaRepository.deleteById(id);
        
        saveHistory(EntityType.TEACHER, id, OperationType.DELETE, oldValue, null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Room> findAllRooms() {
        return roomJpaRepository.findAll().stream()
            .map(this::toRoomDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Room findRoomById(Long id) {
        return roomJpaRepository.findById(id)
            .map(this::toRoomDomain)
            .orElseThrow(() -> new BusinessException(404, "教室不存在"));
    }
    
    @Override
    public Room saveRoom(Room room) {
        RoomEntity entity;
        OperationType operationType;
        String oldValue = null;
        
        if (room.id() == null) {
            entity = new RoomEntity();
            operationType = OperationType.CREATE;
        } else {
            entity = roomJpaRepository.findById(room.id())
                .orElseThrow(() -> new BusinessException(404, "教室不存在"));
            oldValue = toJson(toRoomDomain(entity));
            operationType = OperationType.UPDATE;
        }
        
        entity.setCode(room.code());
        entity.setCampus(room.campus());
        entity.setCapacity(room.capacity());
        entity.setMultimedia(room.multimedia());
        entity.setUpdatedAt(LocalDateTime.now());
        
        RoomEntity saved = roomJpaRepository.save(entity);
        Room result = toRoomDomain(saved);
        
        saveHistory(EntityType.ROOM, saved.getId(), operationType, oldValue, toJson(result));
        
        return result;
    }
    
    @Override
    public void deleteRoom(Long id) {
        RoomEntity entity = roomJpaRepository.findById(id)
            .orElseThrow(() -> new BusinessException(404, "教室不存在"));
        
        String oldValue = toJson(toRoomDomain(entity));
        roomJpaRepository.deleteById(id);
        
        saveHistory(EntityType.ROOM, id, OperationType.DELETE, oldValue, null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ClassGroup> findAllClassGroups() {
        return classGroupJpaRepository.findAll().stream()
            .map(this::toClassGroupDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public ClassGroup findClassGroupById(Long id) {
        return classGroupJpaRepository.findById(id)
            .map(this::toClassGroupDomain)
            .orElseThrow(() -> new BusinessException(404, "班级不存在"));
    }
    
    @Override
    public ClassGroup saveClassGroup(ClassGroup classGroup) {
        ClassGroupEntity entity;
        OperationType operationType;
        String oldValue = null;
        
        if (classGroup.id() == null) {
            entity = new ClassGroupEntity();
            operationType = OperationType.CREATE;
        } else {
            entity = classGroupJpaRepository.findById(classGroup.id())
                .orElseThrow(() -> new BusinessException(404, "班级不存在"));
            oldValue = toJson(toClassGroupDomain(entity));
            operationType = OperationType.UPDATE;
        }
        
        entity.setName(classGroup.name());
        entity.setMajor(classGroup.major());
        entity.setGrade(classGroup.grade());
        entity.setUpdatedAt(LocalDateTime.now());
        
        ClassGroupEntity saved = classGroupJpaRepository.save(entity);
        ClassGroup result = toClassGroupDomain(saved);
        
        saveHistory(EntityType.CLASS_GROUP, saved.getId(), operationType, oldValue, toJson(result));
        
        return result;
    }
    
    @Override
    public void deleteClassGroup(Long id) {
        ClassGroupEntity entity = classGroupJpaRepository.findById(id)
            .orElseThrow(() -> new BusinessException(404, "班级不存在"));
        
        String oldValue = toJson(toClassGroupDomain(entity));
        classGroupJpaRepository.deleteById(id);
        
        saveHistory(EntityType.CLASS_GROUP, id, OperationType.DELETE, oldValue, null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Course> findAllCourses() {
        return courseJpaRepository.findAll().stream()
            .map(this::toCourseDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Course findCourseById(Long id) {
        return courseJpaRepository.findById(id)
            .map(this::toCourseDomain)
            .orElseThrow(() -> new BusinessException(404, "课程不存在"));
    }
    
    @Override
    public Course saveCourse(Course course) {
        CourseEntity entity;
        OperationType operationType;
        String oldValue = null;
        
        if (course.id() == null) {
            entity = new CourseEntity();
            operationType = OperationType.CREATE;
        } else {
            entity = courseJpaRepository.findById(course.id())
                .orElseThrow(() -> new BusinessException(404, "课程不存在"));
            oldValue = toJson(toCourseDomain(entity));
            operationType = OperationType.UPDATE;
        }
        
        entity.setName(course.name());
        entity.setWeeklyHours(course.weeklyHours());
        entity.setStudentCount(course.studentCount());
        entity.setRequireMultimedia(course.requireMultimedia());
        entity.setTeacherId(course.teacherId());
        entity.setClassGroupId(course.classGroupId());
        entity.setUpdatedAt(LocalDateTime.now());
        
        CourseEntity saved = courseJpaRepository.save(entity);
        Course result = toCourseDomain(saved);
        
        saveHistory(EntityType.COURSE, saved.getId(), operationType, oldValue, toJson(result));
        
        return result;
    }
    
    @Override
    public void deleteCourse(Long id) {
        CourseEntity entity = courseJpaRepository.findById(id)
            .orElseThrow(() -> new BusinessException(404, "课程不存在"));
        
        String oldValue = toJson(toCourseDomain(entity));
        courseJpaRepository.deleteById(id);
        
        saveHistory(EntityType.COURSE, id, OperationType.DELETE, oldValue, null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LessonAssignment> findAssignmentsBySemesterId(String semesterId) {
        return assignmentJpaRepository.findBySemesterId(semesterId).stream()
            .map(this::toLessonAssignmentDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    public LessonAssignment saveAssignment(LessonAssignment assignment) {
        TimetableAssignmentEntity entity = new TimetableAssignmentEntity();
        
        if (assignment.assignmentId() != null) {
            entity = assignmentJpaRepository.findById(assignment.assignmentId())
                .orElse(new TimetableAssignmentEntity());
        }
        
        String semesterId = assignment.semesterId() != null ? assignment.semesterId() : "default";
        entity.setSemesterId(semesterId);
        entity.setCourseId(assignment.courseId());
        entity.setCourseName(assignment.courseName());
        entity.setTeacherId(assignment.teacherId());
        entity.setClassGroupId(assignment.classGroupId());
        entity.setRoomId(assignment.roomId());
        entity.setRoomCode(assignment.roomCode());
        entity.setDayOfWeek(assignment.dayOfWeek());
        entity.setPeriod(assignment.period());
        entity.setUpdatedAt(LocalDateTime.now());
        
        TimetableAssignmentEntity saved = assignmentJpaRepository.save(entity);
        
        return toLessonAssignmentDomain(saved);
    }
    
    @Override
    public void deleteAssignment(Long id) {
        assignmentJpaRepository.deleteById(id);
    }
    
    @Override
    public void deleteAssignmentsBySemesterId(String semesterId) {
        assignmentJpaRepository.deleteBySemesterId(semesterId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Timeslot> findDefaultTimeslots() {
        return IntStream.rangeClosed(1, 5)
            .boxed()
            .flatMap(day -> IntStream.rangeClosed(1, 6)
                .mapToObj(period -> new Timeslot(day, period)))
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsCourseByTeacherId(Long teacherId) {
        return courseJpaRepository.existsByTeacherId(teacherId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsCourseByClassGroupId(Long classGroupId) {
        return courseJpaRepository.existsByClassGroupId(classGroupId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsRoomByCode(String code) {
        return roomJpaRepository.existsByCode(code);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsRoomByCodeAndIdNot(String code, Long id) {
        return roomJpaRepository.existsByCodeAndIdNot(code, id);
    }
    
    private Teacher toTeacherDomain(TeacherEntity entity) {
        return new Teacher(entity.getId(), entity.getName(), entity.getDepartment(), entity.getTitle());
    }
    
    private Room toRoomDomain(RoomEntity entity) {
        return new Room(entity.getId(), entity.getCode(), entity.getCampus(), 
                        entity.getCapacity(), entity.getMultimedia());
    }
    
    private ClassGroup toClassGroupDomain(ClassGroupEntity entity) {
        return new ClassGroup(entity.getId(), entity.getName(), entity.getMajor(), entity.getGrade());
    }
    
    private Course toCourseDomain(CourseEntity entity) {
        return new Course(entity.getId(), entity.getName(), entity.getWeeklyHours(),
                          entity.getStudentCount(), entity.getRequireMultimedia(),
                          entity.getTeacherId(), entity.getClassGroupId());
    }
    
    private LessonAssignment toLessonAssignmentDomain(TimetableAssignmentEntity entity) {
        return new LessonAssignment(entity.getId(), entity.getCourseId(), entity.getCourseName(),
                                     entity.getTeacherId(), entity.getClassGroupId(),
                                     entity.getRoomId(), entity.getRoomCode(),
                                     entity.getDayOfWeek(), entity.getPeriod(), entity.getSemesterId());
    }
    
    private void saveHistory(EntityType entityType, Long entityId, OperationType operationType,
                             String oldValue, String newValue) {
        try {
            DataHistoryEntity history = new DataHistoryEntity();
            history.setEntityType(entityType);
            history.setEntityId(entityId);
            history.setOperationType(operationType);
            history.setOldValue(oldValue);
            history.setNewValue(newValue);
            historyJpaRepository.save(history);
        } catch (Exception e) {
            // 历史记录保存失败不影响主流程
        }
    }
    
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }
}
