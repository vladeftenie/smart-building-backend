package com.smartbuilding.controller;

import com.smartbuilding.dto.request.AlertRequest;
import com.smartbuilding.dto.response.AlertResponse;
import com.smartbuilding.dto.response.PageResponse;
import com.smartbuilding.service.AlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
@Tag(name = "Alerts", description = "Alert management endpoints")
public class AlertController {

    private final AlertService alertService;

    @PostMapping
    @Operation(summary = "Create a new alert (sends email notification)")
    public ResponseEntity<AlertResponse> create(@Valid @RequestBody AlertRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(alertService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get alert by ID")
    public ResponseEntity<AlertResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(alertService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Get all alerts with optional search")
    public ResponseEntity<PageResponse<AlertResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(alertService.getAll(page, size, search));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get alerts by user ID")
    public ResponseEntity<PageResponse<AlertResponse>> getByUser(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(alertService.getByUserId(userId, page, size));
    }

    @PatchMapping("/{id}/resolve")
    @Operation(summary = "Mark alert as resolved")
    public ResponseEntity<AlertResponse> resolve(@PathVariable UUID id) {
        return ResponseEntity.ok(alertService.resolve(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete alert")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        alertService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
