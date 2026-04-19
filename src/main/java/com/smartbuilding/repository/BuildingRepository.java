package com.smartbuilding.repository;

import com.smartbuilding.entity.Building;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface BuildingRepository extends JpaRepository<Building, UUID> {

    Page<Building> findByCreatedById(UUID userId, Pageable pageable);

    @Query("SELECT b FROM Building b WHERE LOWER(b.name) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(b.address) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Building> searchByNameOrAddress(@Param("search") String search, Pageable pageable);
}
