package com.ics.edu.scheduling.infrastructure.repository;

import com.ics.edu.scheduling.infrastructure.entity.RoomEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoomJpaRepository extends JpaRepository<RoomEntity, Long> {
    
    Optional<RoomEntity> findByCode(String code);
    
    boolean existsByCode(String code);
    
    boolean existsByCodeAndIdNot(String code, Long id);
    
    List<RoomEntity> findByCampus(String campus);
    
    List<RoomEntity> findByMultimediaTrue();
    
    List<RoomEntity> findByCapacityGreaterThanEqual(Integer capacity);
}
