package com.smartbuilding.controller;

import com.smartbuilding.dto.request.BuildingRequest;
import com.smartbuilding.dto.response.BuildingResponse;
import com.smartbuilding.dto.response.PageResponse;
import com.smartbuilding.service.BuildingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/buildings")
@RequiredArgsConstructor
@Tag(name = "Buildings", description = "Building management endpoints")
public class BuildingController {

    private final BuildingService buildingService;

    @PostMapping
    @Operation(summary = "Create a new building")
    public ResponseEntity<BuildingResponse> create(@Valid @RequestBody BuildingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(buildingService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get building by ID")
    public ResponseEntity<BuildingResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(buildingService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Get all buildings with optional search")
    public ResponseEntity<PageResponse<BuildingResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(buildingService.getAll(page, size, search));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update building (owner or admin)")
    public ResponseEntity<BuildingResponse> update(@PathVariable UUID id, @Valid @RequestBody BuildingRequest request) {
        return ResponseEntity.ok(buildingService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete building (owner or admin)")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        buildingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
