package com.smartbuilding.service;

import com.smartbuilding.dto.request.RoomRequest;
import com.smartbuilding.dto.response.PageResponse;
import com.smartbuilding.dto.response.RoomResponse;
import com.smartbuilding.entity.Building;
import com.smartbuilding.entity.Room;
import com.smartbuilding.exception.ResourceNotFoundException;
import com.smartbuilding.repository.BuildingRepository;
import com.smartbuilding.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final BuildingRepository buildingRepository;

    public RoomResponse create(RoomRequest request) {
        Building building = buildingRepository.findById(request.getBuildingId())
                .orElseThrow(() -> new ResourceNotFoundException("Building", "id", request.getBuildingId()));

        Room room = Room.builder()
                .name(request.getName())
                .floor(request.getFloor())
                .building(building)
                .build();

        return mapToResponse(roomRepository.save(room));
    }

    public RoomResponse getById(UUID id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));
        return mapToResponse(room);
    }

    public PageResponse<RoomResponse> getByBuildingId(UUID buildingId, int page, int size, String search) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("floor").ascending().and(Sort.by("name")));
        Page<Room> roomsPage;

        if (search != null && !search.isBlank()) {
            roomsPage = roomRepository.searchByNameInBuilding(buildingId, search, pageRequest);
        } else {
            roomsPage = roomRepository.findByBuildingId(buildingId, pageRequest);
        }

        return toPageResponse(roomsPage);
    }

    public RoomResponse update(UUID id, RoomRequest request) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));

        Building building = buildingRepository.findById(request.getBuildingId())
                .orElseThrow(() -> new ResourceNotFoundException("Building", "id", request.getBuildingId()));

        room.setName(request.getName());
        room.setFloor(request.getFloor());
        room.setBuilding(building);

        return mapToResponse(roomRepository.save(room));
    }

    public void delete(UUID id) {
        if (!roomRepository.existsById(id)) {
            throw new ResourceNotFoundException("Room", "id", id);
        }
        roomRepository.deleteById(id);
    }

    private RoomResponse mapToResponse(Room room) {
        RoomResponse response = new RoomResponse();
        response.setId(room.getId());
        response.setName(room.getName());
        response.setFloor(room.getFloor());
        response.setBuildingId(room.getBuilding().getId());
        response.setBuildingName(room.getBuilding().getName());
        response.setDeviceCount(room.getDevices() != null ? room.getDevices().size() : 0);
        response.setCreatedAt(room.getCreatedAt());
        response.setUpdatedAt(room.getUpdatedAt());
        return response;
    }

    private PageResponse<RoomResponse> toPageResponse(Page<Room> page) {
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
