package com.ics.edu.scheduling.infrastructure.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "timetable_assignment", indexes = {
    @Index(name = "idx_timetable_semester", columnList = "semester_id"),
    @Index(name = "idx_timetable_teacher_time", columnList = "teacher_id, day_of_week, period"),
    @Index(name = "idx_timetable_class_time", columnList = "class_group_id, day_of_week, period"),
    @Index(name = "idx_timetable_room_time", columnList = "room_id, day_of_week, period")
})
public class TimetableAssignmentEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "semester_id", nullable = false, length = 32)
    private String semesterId;
    
    @Column(name = "course_id", nullable = false)
    private Long courseId;
    
    @Column(name = "course_name", nullable = false, length = 128)
    private String courseName;
    
    @Column(name = "teacher_id", nullable = false)
    private Long teacherId;
    
    @Column(name = "class_group_id", nullable = false)
    private Long classGroupId;
    
    @Column(name = "room_id", nullable = false)
    private Long roomId;
    
    @Column(name = "room_code", nullable = false, length = 32)
    private String roomCode;
    
    @Column(name = "day_of_week", nullable = false)
    private Integer dayOfWeek;
    
    @Column(nullable = false)
    private Integer period;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public TimetableAssignmentEntity() {
        this.createdAt = LocalDateTime.now();
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getSemesterId() {
        return semesterId;
    }
    
    public void setSemesterId(String semesterId) {
        this.semesterId = semesterId;
    }
    
    public Long getCourseId() {
        return courseId;
    }
    
    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }
    
    public String getCourseName() {
        return courseName;
    }
    
    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }
    
    public Long getTeacherId() {
        return teacherId;
    }
    
    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }
    
    public Long getClassGroupId() {
        return classGroupId;
    }
    
    public void setClassGroupId(Long classGroupId) {
        this.classGroupId = classGroupId;
    }
    
    public Long getRoomId() {
        return roomId;
    }
    
    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }
    
    public String getRoomCode() {
        return roomCode;
    }
    
    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }
    
    public Integer getDayOfWeek() {
        return dayOfWeek;
    }
    
    public void setDayOfWeek(Integer dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }
    
    public Integer getPeriod() {
        return period;
    }
    
    public void setPeriod(Integer period) {
        this.period = period;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
