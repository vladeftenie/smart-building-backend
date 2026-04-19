package com.smartbuilding.service;

import com.smartbuilding.dto.request.DeviceReadingRequest;
import com.smartbuilding.dto.response.DeviceReadingResponse;
import com.smartbuilding.dto.response.PageResponse;
import com.smartbuilding.entity.Device;
import com.smartbuilding.entity.DeviceReading;
import com.smartbuilding.exception.ResourceNotFoundException;
import com.smartbuilding.repository.DeviceReadingRepository;
import com.smartbuilding.repository.DeviceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeviceReadingService {

    private final DeviceReadingRepository readingRepository;
    private final DeviceRepository deviceRepository;

    public DeviceReadingResponse create(DeviceReadingRequest request) {
        Device device = deviceRepository.findById(request.getDeviceId())
                .orElseThrow(() -> new ResourceNotFoundException("Device", "id", request.getDeviceId()));

        DeviceReading reading = DeviceReading.builder()
                .value(request.getValue())
                .unit(request.getUnit())
                .timestamp(LocalDateTime.now())
                .device(device)
                .build();

        return mapToResponse(readingRepository.save(reading));
    }

    public PageResponse<DeviceReadingResponse> getByDeviceId(UUID deviceId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("timestamp").descending());
        Page<DeviceReading> readingsPage = readingRepository.findByDeviceId(deviceId, pageRequest);
        return toPageResponse(readingsPage);
    }

    public PageResponse<DeviceReadingResponse> getByDeviceIdAndTimeRange(UUID deviceId, LocalDateTime start, LocalDateTime end, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("timestamp").descending());
        Page<DeviceReading> readingsPage = readingRepository.findByDeviceIdAndTimestampBetween(deviceId, start, end, pageRequest);
        return toPageResponse(readingsPage);
    }

    public void delete(UUID id) {
        if (!readingRepository.existsById(id)) {
            throw new ResourceNotFoundException("DeviceReading", "id", id);
        }
        readingRepository.deleteById(id);
    }

    private DeviceReadingResponse mapToResponse(DeviceReading reading) {
        DeviceReadingResponse response = new DeviceReadingResponse();
        response.setId(reading.getId());
        response.setValue(reading.getValue());
        response.setUnit(reading.getUnit());
        response.setTimestamp(reading.getTimestamp());
        response.setDeviceId(reading.getDevice().getId());
        response.setDeviceName(reading.getDevice().getName());
        return response;
    }

    private PageResponse<DeviceReadingResponse> toPageResponse(Page<DeviceReading> page) {
        return new PageResponse<>(
                page.getContent().stream().map(this::mapToResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}
