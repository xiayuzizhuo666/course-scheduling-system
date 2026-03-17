package com.ics.edu.scheduling.infrastructure.repository;

import com.ics.edu.scheduling.infrastructure.entity.SemesterEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SemesterJpaRepository extends JpaRepository<SemesterEntity, Long> {
    
    Optional<SemesterEntity> findBySemesterId(String semesterId);
    
    List<SemesterEntity> findByIsActiveTrue();
    
    Optional<SemesterEntity> findByIsCurrentTrue();
    
    List<SemesterEntity> findByIsActiveTrueOrderByStartDateDesc();
    
    @Modifying
    @Query("UPDATE SemesterEntity s SET s.isCurrent = false")
    int clearCurrentSemester();
    
    @Modifying
    @Query("UPDATE SemesterEntity s SET s.isCurrent = true WHERE s.semesterId = :semesterId")
    int setCurrentSemester(@Param("semesterId") String semesterId);
    
    @Query("SELECT s FROM SemesterEntity s WHERE s.isActive = true AND s.startDate <= :date AND s.endDate >= :date")
    Optional<SemesterEntity> findByDateInRange(@Param("date") java.time.LocalDate date);
}
