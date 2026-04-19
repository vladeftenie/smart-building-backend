package com.smartbuilding.repository;

import com.smartbuilding.entity.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface RoomRepository extends JpaRepository<Room, UUID> {

    Page<Room> findByBuildingId(UUID buildingId, Pageable pageable);

    @Query("SELECT r FROM Room r WHERE r.building.id = :buildingId AND LOWER(r.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Room> searchByNameInBuilding(@Param("buildingId") UUID buildingId, @Param("search") String search, Pageable pageable);
}
