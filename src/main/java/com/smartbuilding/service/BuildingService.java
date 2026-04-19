package com.smartbuilding.service;

import com.smartbuilding.dto.request.BuildingRequest;
import com.smartbuilding.dto.response.BuildingResponse;
import com.smartbuilding.dto.response.PageResponse;
import com.smartbuilding.entity.Building;
import com.smartbuilding.entity.User;
import com.smartbuilding.enums.UserRole;
import com.smartbuilding.exception.ForbiddenException;
import com.smartbuilding.exception.ResourceNotFoundException;
import com.smartbuilding.repository.BuildingRepository;
import com.smartbuilding.repository.UserRepository;
import com.smartbuilding.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BuildingService {

    private final BuildingRepository buildingRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    public BuildingResponse create(BuildingRequest request) {
        UserPrincipal current = userService.getCurrentUser();
        User user = userRepository.findById(current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", current.getId()));

        Building building = Building.builder()
                .name(request.getName())
                .address(request.getAddress())
                .description(request.getDescription())
                .createdBy(user)
                .build();

        return mapToResponse(buildingRepository.save(building));
    }

    public BuildingResponse getById(UUID id) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Building", "id", id));
        return mapToResponse(building);
    }

    public PageResponse<BuildingResponse> getAll(int page, int size, String search) {
        Page<Building> buildingsPage;
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());

        if (search != null && !search.isBlank()) {
            buildingsPage = buildingRepository.searchByNameOrAddress(search, pageRequest);
        } else {
            buildingsPage = buildingRepository.findAll(pageRequest);
        }

        return toPageResponse(buildingsPage);
    }

    public BuildingResponse update(UUID id, BuildingRequest request) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Building", "id", id));

        checkOwnershipOrAdmin(building);

        building.setName(request.getName());
        building.setAddress(request.getAddress());
        building.setDescription(request.getDescription());

        return mapToResponse(buildingRepository.save(building));
    }

    public void delete(UUID id) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Building", "id", id));
        checkOwnershipOrAdmin(building);
        buildingRepository.delete(building);
    }

    private void checkOwnershipOrAdmin(Building building) {
        UserPrincipal current = userService.getCurrentUser();
        if (!building.getCreatedBy().getId().equals(current.getId()) && !userService.hasRole(UserRole.ADMIN)) {
            throw new ForbiddenException("You don't have permission to modify this building");
        }
    }

    private BuildingResponse mapToResponse(Building building) {
        BuildingResponse response = new BuildingResponse();
        response.setId(building.getId());
        response.setName(building.getName());
        response.setAddress(building.getAddress());
        response.setDescription(building.getDescription());
        response.setCreatedById(building.getCreatedBy().getId());
        response.setCreatedByName(building.getCreatedBy().getName());
        response.setRoomCount(building.getRooms() != null ? building.getRooms().size() : 0);
        response.setCreatedAt(building.getCreatedAt());
        response.setUpdatedAt(building.getUpdatedAt());
        return response;
    }

    private PageResponse<BuildingResponse> toPageResponse(Page<Building> page) {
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
