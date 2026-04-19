package com.smartbuilding.repository;

import com.smartbuilding.entity.Device;
import com.smartbuilding.enums.DeviceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface DeviceRepository extends JpaRepository<Device, UUID> {

    Page<Device> findByRoomId(UUID roomId, Pageable pageable);

    Page<Device> findByType(DeviceType type, Pageable pageable);

    @Query("SELECT d FROM Device d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Device> searchByName(@Param("search") String search, Pageable pageable);

    @Query("SELECT d FROM Device d WHERE d.room.building.id = :buildingId")
    Page<Device> findByBuildingId(@Param("buildingId") UUID buildingId, Pageable pageable);
}
