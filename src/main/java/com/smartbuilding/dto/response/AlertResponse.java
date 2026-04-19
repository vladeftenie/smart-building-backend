package com.smartbuilding.dto.response;

import com.smartbuilding.enums.AlertSeverity;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class AlertResponse {
    private UUID id;
    private String message;
    private AlertSeverity severity;
    private Boolean resolved;
    private UUID deviceId;
    private String deviceName;
    private UUID userId;
    private String userName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
