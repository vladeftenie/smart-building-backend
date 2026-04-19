package com.smartbuilding.dto.request;

import com.smartbuilding.enums.AlertSeverity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class AlertRequest {
    @NotBlank
    private String message;

    @NotNull
    private AlertSeverity severity;

    @NotNull
    private UUID deviceId;
}
