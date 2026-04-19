package com.smartbuilding.controller;

import com.smartbuilding.dto.request.DeviceRequest;
import com.smartbuilding.dto.response.DeviceResponse;
import com.smartbuilding.dto.response.PageResponse;
import com.smartbuilding.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
@Tag(name = "Devices", description = "Device management endpoints")
public class DeviceController {

    private final DeviceService deviceService;

    @PostMapping
    @Operation(summary = "Create a new device")
    public ResponseEntity<DeviceResponse> create(@Valid @RequestBody DeviceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(deviceService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get device by ID")
    public ResponseEntity<DeviceResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(deviceService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Get all devices with optional search")
    public ResponseEntity<PageResponse<DeviceResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(deviceService.getAll(page, size, search));
    }

    @GetMapping("/room/{roomId}")
    @Operation(summary = "Get devices by room ID")
    public ResponseEntity<PageResponse<DeviceResponse>> getByRoom(
            @PathVariable UUID roomId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(deviceService.getByRoomId(roomId, page, size));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update device")
    public ResponseEntity<DeviceResponse> update(@PathVariable UUID id, @Valid @RequestBody DeviceRequest request) {
        return ResponseEntity.ok(deviceService.update(id, request));
    }

    @PatchMapping("/{id}/toggle")
    @Operation(summary = "Toggle device active status")
    public ResponseEntity<DeviceResponse> toggleActive(@PathVariable UUID id) {
        return ResponseEntity.ok(deviceService.toggleActive(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete device")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deviceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
