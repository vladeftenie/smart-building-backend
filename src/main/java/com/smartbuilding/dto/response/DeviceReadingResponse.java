package com.smartbuilding.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class DeviceReadingResponse {
    private UUID id;
    private Double value;
    private String unit;
    private LocalDateTime timestamp;
    private UUID deviceId;
    private String deviceName;
}
