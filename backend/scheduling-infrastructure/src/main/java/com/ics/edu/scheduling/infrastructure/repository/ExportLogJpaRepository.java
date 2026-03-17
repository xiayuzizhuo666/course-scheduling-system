package com.ics.edu.scheduling.infrastructure.repository;

import com.ics.edu.scheduling.infrastructure.entity.ExportLogEntity;
import com.ics.edu.scheduling.infrastructure.entity.ExportLogEntity.ExportDimension;
import com.ics.edu.scheduling.infrastructure.entity.ExportLogEntity.ExportFormat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ExportLogJpaRepository extends JpaRepository<ExportLogEntity, Long> {

    List<ExportLogEntity> findByUserIdOrderByCreatedAtDesc(Long userId);

    Page<ExportLogEntity> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<ExportLogEntity> findBySemesterIdOrderByCreatedAtDesc(String semesterId);

    List<ExportLogEntity> findByUserIdAndSemesterIdOrderByCreatedAtDesc(Long userId, String semesterId);

    List<ExportLogEntity> findByDimensionAndFormat(ExportDimension dimension, ExportFormat format);

    List<ExportLogEntity> findByStatus(String status);

    List<ExportLogEntity> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);

    long countByUserIdAndCreatedAtAfter(Long userId, LocalDateTime after);

    long countByStatus(String status);
}
