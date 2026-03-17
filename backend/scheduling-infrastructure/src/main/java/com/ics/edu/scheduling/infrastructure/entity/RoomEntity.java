package com.ics.edu.scheduling.infrastructure.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Index;
import java.time.LocalDateTime;

@Entity
@Table(name = "room", uniqueConstraints = {
    @UniqueConstraint(columnNames = "code")
}, indexes = {
    @Index(name = "idx_room_campus", columnList = "campus"),
    @Index(name = "idx_room_status", columnList = "status")
})
public class RoomEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 32, unique = true)
    private String code;
    
    @Column(nullable = false, length = 64)
    private String campus;
    
    @Column(nullable = false)
    private Integer capacity;
    
    @Column(nullable = false)
    private Boolean multimedia;
    
    @Column(name = "floor")
    private Integer floor;
    
    @Column(name = "room_type", length = 32)
    private String roomType;
    
    @Column(name = "equipment", length = 512)
    private String equipment;
    
    @Column(length = 16)
    private String status;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public RoomEntity() {
        this.createdAt = LocalDateTime.now();
        this.multimedia = false;
        this.status = "NORMAL";
        this.roomType = "ORDINARY";
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public Boolean getMultimedia() { return multimedia; }
    public void setMultimedia(Boolean multimedia) { this.multimedia = multimedia; }
    public Integer getFloor() { return floor; }
    public void setFloor(Integer floor) { this.floor = floor; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public String getEquipment() { return equipment; }
    public void setEquipment(String equipment) { this.equipment = equipment; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
