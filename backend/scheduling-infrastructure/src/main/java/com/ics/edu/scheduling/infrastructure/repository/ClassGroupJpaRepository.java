package com.ics.edu.scheduling.infrastructure.repository;

import com.ics.edu.scheduling.infrastructure.entity.ClassGroupEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClassGroupJpaRepository extends JpaRepository<ClassGroupEntity, Long> {
    
    List<ClassGroupEntity> findByGrade(Integer grade);
    
    List<ClassGroupEntity> findByMajor(String major);
    
    boolean existsByNameAndGrade(String name, Integer grade);
}
