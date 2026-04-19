package com.smartbuilding.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class BuildingResponse {
    private UUID id;
    private String name;
    private String address;
    private String description;
    private UUID createdById;
    private String createdByName;
    private int roomCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
