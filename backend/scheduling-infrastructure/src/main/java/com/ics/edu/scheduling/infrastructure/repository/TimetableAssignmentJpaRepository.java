package com.ics.edu.scheduling.infrastructure.repository;

import com.ics.edu.scheduling.infrastructure.entity.TimetableAssignmentEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TimetableAssignmentJpaRepository extends JpaRepository<TimetableAssignmentEntity, Long> {
    
    List<TimetableAssignmentEntity> findBySemesterId(String semesterId);
    
    List<TimetableAssignmentEntity> findBySemesterIdAndTeacherId(String semesterId, Long teacherId);
    
    List<TimetableAssignmentEntity> findBySemesterIdAndClassGroupId(String semesterId, Long classGroupId);
    
    List<TimetableAssignmentEntity> findBySemesterIdAndRoomId(String semesterId, Long roomId);
    
    @Modifying
    @Query("DELETE FROM TimetableAssignmentEntity t WHERE t.semesterId = :semesterId")
    int deleteBySemesterId(@Param("semesterId") String semesterId);
    
    boolean existsBySemesterId(String semesterId);
    
    @Query("SELECT t FROM TimetableAssignmentEntity t WHERE t.semesterId = :semesterId " +
           "AND t.dayOfWeek = :dayOfWeek AND t.period = :period")
    List<TimetableAssignmentEntity> findBySemesterIdAndTimeSlot(
        @Param("semesterId") String semesterId,
        @Param("dayOfWeek") Integer dayOfWeek,
        @Param("period") Integer period);
}
