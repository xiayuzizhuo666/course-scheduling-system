package com.ics.edu.scheduling.api.service;

import com.ics.edu.scheduling.core.domain.LessonAssignment;
import com.ics.edu.scheduling.core.model.CopyConflict;
import com.ics.edu.scheduling.core.model.CopyOptions;
import com.ics.edu.scheduling.core.model.CopyResult;
import com.ics.edu.scheduling.core.service.TimetableCopyService;
import com.ics.edu.scheduling.infrastructure.service.PersistentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class DefaultTimetableCopyService implements TimetableCopyService {

    private final PersistentRepository persistentRepository;

    public DefaultTimetableCopyService(PersistentRepository persistentRepository) {
        this.persistentRepository = persistentRepository;
    }

    @Override
    @Transactional
    public CopyResult copyTimetable(String sourceSemesterId, String targetSemesterId, CopyOptions options) {
        List<LessonAssignment> sourceAssignments = persistentRepository.findAssignmentsBySemesterId(sourceSemesterId);
        
        if (sourceAssignments.isEmpty()) {
            return CopyResult.failure("源学期无课表数据");
        }
        
        List<LessonAssignment> targetAssignments = persistentRepository.findAssignmentsBySemesterId(targetSemesterId);
        
        if (!targetAssignments.isEmpty() && !options.overwriteExisting()) {
            return CopyResult.failure("目标学期已存在课表数据，请选择覆盖选项");
        }
        
        if (options.overwriteExisting()) {
            persistentRepository.deleteAssignmentsBySemesterId(targetSemesterId);
            targetAssignments = new ArrayList<>();
        }
        
        List<CopyConflict> conflicts = new ArrayList<>();
        List<LessonAssignment> toCopy = new ArrayList<>();
        int skippedCount = 0;
        
        Set<String> existingSlots = buildSlotKeys(targetAssignments);
        
        for (LessonAssignment source : sourceAssignments) {
            String slotKey = buildSlotKey(source);
            
            if (existingSlots.contains(slotKey)) {
                if (options.skipConflicts()) {
                    skippedCount++;
                    continue;
                }
            }
            
            LessonAssignment copied = new LessonAssignment(
                null,
                source.courseId(),
                source.courseName(),
                source.teacherId(),
                source.classGroupId(),
                source.roomId(),
                source.roomCode(),
                source.dayOfWeek(),
                source.period(),
                targetSemesterId
            );
            
            toCopy.add(copied);
        }
        
        for (LessonAssignment assignment : toCopy) {
            persistentRepository.saveAssignment(assignment);
        }
        
        if (options.validateAfterCopy()) {
            conflicts = detectConflicts(targetSemesterId);
        }
        
        return new CopyResult(
            true,
            sourceSemesterId,
            targetSemesterId,
            toCopy.size(),
            skippedCount,
            conflicts.size(),
            conflicts,
            null
        );
    }
    
    @Override
    public CopyResult copyWithConflictCheck(String sourceSemesterId, String targetSemesterId) {
        return copyTimetable(sourceSemesterId, targetSemesterId, CopyOptions.defaultOptions());
    }
    
    private Set<String> buildSlotKeys(List<LessonAssignment> assignments) {
        Set<String> keys = new HashSet<>();
        for (LessonAssignment a : assignments) {
            keys.add(buildSlotKey(a));
        }
        return keys;
    }
    
    private String buildSlotKey(LessonAssignment a) {
        return a.teacherId() + "-" + a.roomId() + "-" + a.classGroupId() + "-" + 
               a.dayOfWeek() + "-" + a.period();
    }
    
    private List<CopyConflict> detectConflicts(String semesterId) {
        List<LessonAssignment> assignments = persistentRepository.findAssignmentsBySemesterId(semesterId);
        List<CopyConflict> conflicts = new ArrayList<>();
        
        Set<String> teacherSlots = new HashSet<>();
        Set<String> roomSlots = new HashSet<>();
        Set<String> classSlots = new HashSet<>();
        
        for (LessonAssignment a : assignments) {
            String teacherKey = a.teacherId() + "-" + a.dayOfWeek() + "-" + a.period();
            String roomKey = a.roomId() + "-" + a.dayOfWeek() + "-" + a.period();
            String classKey = a.classGroupId() + "-" + a.dayOfWeek() + "-" + a.period();
            
            if (teacherSlots.contains(teacherKey)) {
                conflicts.add(CopyConflict.teacherConflict(a.courseId(), a.courseName(), "教师"));
            }
            if (roomSlots.contains(roomKey)) {
                conflicts.add(CopyConflict.roomConflict(a.courseId(), a.courseName(), a.roomCode()));
            }
            if (classSlots.contains(classKey)) {
                conflicts.add(CopyConflict.classConflict(a.courseId(), a.courseName(), "班级"));
            }
            
            teacherSlots.add(teacherKey);
            roomSlots.add(roomKey);
            classSlots.add(classKey);
        }
        
        return conflicts;
    }
}
