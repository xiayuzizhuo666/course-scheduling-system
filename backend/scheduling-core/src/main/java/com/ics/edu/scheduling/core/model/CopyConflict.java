package com.ics.edu.scheduling.core.model;

public record CopyConflict(
    String conflictType,
    Long courseId,
    String courseName,
    String description
) {
    public static CopyConflict teacherConflict(Long courseId, String courseName, String teacherName) {
        return new CopyConflict("TEACHER_CONFLICT", courseId, courseName, 
            "教师 " + teacherName + " 存在时间冲突");
    }
    
    public static CopyConflict roomConflict(Long courseId, String courseName, String roomCode) {
        return new CopyConflict("ROOM_CONFLICT", courseId, courseName, 
            "教室 " + roomCode + " 存在时间冲突");
    }
    
    public static CopyConflict classConflict(Long courseId, String courseName, String className) {
        return new CopyConflict("CLASS_CONFLICT", courseId, courseName, 
            "班级 " + className + " 存在时间冲突");
    }
}
