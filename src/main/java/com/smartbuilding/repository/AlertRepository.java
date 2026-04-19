package com.smartbuilding.repository;

import com.smartbuilding.entity.Alert;
import com.smartbuilding.enums.AlertSeverity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface AlertRepository extends JpaRepository<Alert, UUID> {

    Page<Alert> findByUserId(UUID userId, Pageable pageable);

    Page<Alert> findByDeviceId(UUID deviceId, Pageable pageable);

    Page<Alert> findByResolved(Boolean resolved, Pageable pageable);

    Page<Alert> findBySeverity(AlertSeverity severity, Pageable pageable);

    @Query("SELECT a FROM Alert a WHERE LOWER(a.message) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Alert> searchByMessage(@Param("search") String search, Pageable pageable);
}
