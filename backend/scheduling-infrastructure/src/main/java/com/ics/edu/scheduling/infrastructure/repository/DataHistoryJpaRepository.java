package com.ics.edu.scheduling.infrastructure.repository;

import com.ics.edu.scheduling.infrastructure.entity.DataHistoryEntity;
import com.ics.edu.scheduling.infrastructure.entity.DataHistoryEntity.EntityType;
import com.ics.edu.scheduling.infrastructure.entity.DataHistoryEntity.OperationType;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DataHistoryJpaRepository extends JpaRepository<DataHistoryEntity, Long> {
    
    List<DataHistoryEntity> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(
        EntityType entityType, Long entityId);
    
    Page<DataHistoryEntity> findByEntityTypeOrderByCreatedAtDesc(
        EntityType entityType, Pageable pageable);
    
    Page<DataHistoryEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    List<DataHistoryEntity> findByEntityTypeAndOperationTypeOrderByCreatedAtDesc(
        EntityType entityType, OperationType operationType);
    
    @Query("SELECT h FROM DataHistoryEntity h WHERE h.createdAt BETWEEN :startTime AND :endTime " +
           "ORDER BY h.createdAt DESC")
    List<DataHistoryEntity> findByTimeRange(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT h FROM DataHistoryEntity h WHERE h.entityType = :entityType " +
           "AND h.createdAt BETWEEN :startTime AND :endTime ORDER BY h.createdAt DESC")
    List<DataHistoryEntity> findByEntityTypeAndTimeRange(
        @Param("entityType") EntityType entityType,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime);
}
