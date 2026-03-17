package com.ics.edu.scheduling.infrastructure.repository;

import com.ics.edu.scheduling.infrastructure.entity.TeacherEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TeacherJpaRepository extends JpaRepository<TeacherEntity, Long> {
    
    List<TeacherEntity> findByDepartment(String department);
    
    boolean existsByNameAndDepartment(String name, String department);
}
