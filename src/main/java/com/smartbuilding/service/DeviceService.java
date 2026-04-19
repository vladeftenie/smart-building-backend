package com.smartbuilding.service;

import com.smartbuilding.dto.request.DeviceRequest;
import com.smartbuilding.dto.response.DeviceResponse;
import com.smartbuilding.dto.response.PageResponse;
import com.smartbuilding.entity.Device;
import com.smartbuilding.entity.Room;
import com.smartbuilding.exception.ResourceNotFoundException;
import com.smartbuilding.repository.DeviceRepository;
import com.smartbuilding.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final RoomRepository roomRepository;

    public DeviceResponse create(DeviceRequest request) {
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", request.getRoomId()));

        Device device = Device.builder()
                .name(request.getName())
                .type(request.getType())
                .active(true)
                .room(room)
                .build();

        return mapToResponse(deviceRepository.save(device));
    }

    public DeviceResponse getById(UUID id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device", "id", id));
        return mapToResponse(device);
    }

    public PageResponse<DeviceResponse> getAll(int page, int size, String search) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Device> devicesPage;

        if (search != null && !search.isBlank()) {
            devicesPage = deviceRepository.searchByName(search, pageRequest);
        } else {
            devicesPage = deviceRepository.findAll(pageRequest);
        }

        return toPageResponse(devicesPage);
    }

    public PageResponse<DeviceResponse> getByRoomId(UUID roomId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("name"));
        return toPageResponse(deviceRepository.findByRoomId(roomId, pageRequest));
    }

    public DeviceResponse update(UUID id, DeviceRequest request) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device", "id", id));

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", request.getRoomId()));

        device.setName(request.getName());
        device.setType(request.getType());
        device.setRoom(room);

        return mapToResponse(deviceRepository.save(device));
    }

    public DeviceResponse toggleActive(UUID id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device", "id", id));
        device.setActive(!device.getActive());
        return mapToResponse(deviceRepository.save(device));
    }

    public void delete(UUID id) {
        if (!deviceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Device", "id", id);
        }
        deviceRepository.deleteById(id);
    }

    private DeviceResponse mapToResponse(Device device) {
        DeviceResponse response = new DeviceResponse();
        response.setId(device.getId());
        response.setName(device.getName());
        response.setType(device.getType());
        response.setActive(device.getActive());
        response.setRoomId(device.getRoom().getId());
        response.setRoomName(device.getRoom().getName());
        response.setBuildingName(device.getRoom().getBuilding().getName());
        response.setCreatedAt(device.getCreatedAt());
        response.setUpdatedAt(device.getUpdatedAt());
        return response;
    }

    private PageResponse<DeviceResponse> toPageResponse(Page<Device> page) {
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
