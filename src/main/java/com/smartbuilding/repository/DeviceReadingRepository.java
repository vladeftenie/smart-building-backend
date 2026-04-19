package com.smartbuilding.repository;

import com.smartbuilding.entity.DeviceReading;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.UUID;

public interface DeviceReadingRepository extends JpaRepository<DeviceReading, UUID> {

    Page<DeviceReading> findByDeviceId(UUID deviceId, Pageable pageable);

    Page<DeviceReading> findByDeviceIdAndTimestampBetween(UUID deviceId, LocalDateTime start, LocalDateTime end, Pageable pageable);
}
