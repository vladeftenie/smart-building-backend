package com.smartbuilding.controller;

import com.smartbuilding.dto.request.DeviceReadingRequest;
import com.smartbuilding.dto.response.DeviceReadingResponse;
import com.smartbuilding.dto.response.PageResponse;
import com.smartbuilding.service.DeviceReadingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/readings")
@RequiredArgsConstructor
@Tag(name = "Device Readings", description = "Device reading endpoints")
public class DeviceReadingController {

    private final DeviceReadingService readingService;

    @PostMapping
    @Operation(summary = "Create a new reading")
    public ResponseEntity<DeviceReadingResponse> create(@Valid @RequestBody DeviceReadingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(readingService.create(request));
    }

    @GetMapping("/device/{deviceId}")
    @Operation(summary = "Get readings by device ID")
    public ResponseEntity<PageResponse<DeviceReadingResponse>> getByDevice(
            @PathVariable UUID deviceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(readingService.getByDeviceId(deviceId, page, size));
    }

    @GetMapping("/device/{deviceId}/range")
    @Operation(summary = "Get readings by device ID and time range")
    public ResponseEntity<PageResponse<DeviceReadingResponse>> getByDeviceAndRange(
            @PathVariable UUID deviceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(readingService.getByDeviceIdAndTimeRange(deviceId, start, end, page, size));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a reading")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        readingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
