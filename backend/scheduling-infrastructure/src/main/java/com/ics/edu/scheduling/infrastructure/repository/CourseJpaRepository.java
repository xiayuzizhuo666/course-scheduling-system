package com.ics.edu.scheduling.infrastructure.repository;

import com.ics.edu.scheduling.infrastructure.entity.CourseEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseJpaRepository extends JpaRepository<CourseEntity, Long> {
    
    List<CourseEntity> findByTeacherId(Long teacherId);
    
    List<CourseEntity> findByClassGroupId(Long classGroupId);
    
    List<CourseEntity> findByRequireMultimediaTrue();
    
    boolean existsByTeacherId(Long teacherId);
    
    boolean existsByClassGroupId(Long classGroupId);
}
