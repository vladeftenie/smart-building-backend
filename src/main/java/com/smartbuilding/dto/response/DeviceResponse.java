package com.smartbuilding.dto.response;

import com.smartbuilding.enums.DeviceType;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class DeviceResponse {
    private UUID id;
    private String name;
    private DeviceType type;
    private Boolean active;
    private UUID roomId;
    private String roomName;
    private String buildingName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
