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
@Table(name = "course", indexes = {
    @Index(name = "idx_course_teacher_class", columnList = "teacher_id, class_group_id"),
    @Index(name = "idx_course_code", columnList = "code"),
    @Index(name = "idx_course_type", columnList = "course_type")
})
public class CourseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 128)
    private String name;
    
    @Column(length = 32, unique = true)
    private String code;
    
    @Column
    private Integer credits;
    
    @Column(name = "weekly_hours", nullable = false)
    private Integer weeklyHours;
    
    @Column(name = "total_hours")
    private Integer totalHours;
    
    @Column(name = "student_count", nullable = false)
    private Integer studentCount;
    
    @Column(name = "require_multimedia", nullable = false)
    private Boolean requireMultimedia;
    
    @Column(name = "teacher_id", nullable = false)
    private Long teacherId;
    
    @Column(name = "teacher_name", length = 64)
    private String teacherName;
    
    @Column(name = "class_group_id", nullable = false)
    private Long classGroupId;
    
    @Column(name = "class_group_name", length = 64)
    private String classGroupName;
    
    @Column(name = "course_type", length = 32)
    private String courseType;
    
    @Column(name = "applicable_grade", length = 32)
    private String applicableGrade;
    
    @Column(name = "semester", length = 32)
    private String semester;
    
    @Column(length = 512)
    private String description;
    
    @Column(length = 16)
    private String status;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public CourseEntity() {
        this.createdAt = LocalDateTime.now();
        this.requireMultimedia = false;
        this.courseType = "REQUIRED";
        this.status = "ACTIVE";
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public Integer getCredits() { return credits; }
    public void setCredits(Integer credits) { this.credits = credits; }
    public Integer getWeeklyHours() { return weeklyHours; }
    public void setWeeklyHours(Integer weeklyHours) { this.weeklyHours = weeklyHours; }
    public Integer getTotalHours() { return totalHours; }
    public void setTotalHours(Integer totalHours) { this.totalHours = totalHours; }
    public Integer getStudentCount() { return studentCount; }
    public void setStudentCount(Integer studentCount) { this.studentCount = studentCount; }
    public Boolean getRequireMultimedia() { return requireMultimedia; }
    public void setRequireMultimedia(Boolean requireMultimedia) { this.requireMultimedia = requireMultimedia; }
    public Long getTeacherId() { return teacherId; }
    public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }
    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
    public Long getClassGroupId() { return classGroupId; }
    public void setClassGroupId(Long classGroupId) { this.classGroupId = classGroupId; }
    public String getClassGroupName() { return classGroupName; }
    public void setClassGroupName(String classGroupName) { this.classGroupName = classGroupName; }
    public String getCourseType() { return courseType; }
    public void setCourseType(String courseType) { this.courseType = courseType; }
    public String getApplicableGrade() { return applicableGrade; }
    public void setApplicableGrade(String applicableGrade) { this.applicableGrade = applicableGrade; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
