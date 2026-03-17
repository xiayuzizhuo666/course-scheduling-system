package com.ics.edu.scheduling.infrastructure.repository;

import com.ics.edu.scheduling.infrastructure.entity.TeacherPreferenceEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TeacherPreferenceJpaRepository extends JpaRepository<TeacherPreferenceEntity, Long> {
    
    List<TeacherPreferenceEntity> findByTeacherId(Long teacherId);
    
    List<TeacherPreferenceEntity> findBySemesterId(String semesterId);
    
    List<TeacherPreferenceEntity> findByTeacherIdAndSemesterId(Long teacherId, String semesterId);
    
    List<TeacherPreferenceEntity> findByTeacherIdAndIsActiveTrue(Long teacherId);
    
    List<TeacherPreferenceEntity> findBySemesterIdAndIsActiveTrue(String semesterId);
    
    @Modifying
    @Query("UPDATE TeacherPreferenceEntity t SET t.isActive = false WHERE t.teacherId = :teacherId")
    int deactivateByTeacherId(@Param("teacherId") Long teacherId);
    
    @Modifying
    @Query("DELETE FROM TeacherPreferenceEntity t WHERE t.teacherId = :teacherId AND t.semesterId = :semesterId")
    int deleteByTeacherIdAndSemesterId(@Param("teacherId") Long teacherId, @Param("semesterId") String semesterId);
}
