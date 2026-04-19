package com.smartbuilding.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class RoomResponse {
    private UUID id;
    private String name;
    private Integer floor;
    private UUID buildingId;
    private String buildingName;
    private int deviceCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
