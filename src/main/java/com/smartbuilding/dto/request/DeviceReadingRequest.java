package com.smartbuilding.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class DeviceReadingRequest {
    @NotNull
    private Double value;

    private String unit;

    @NotNull
    private UUID deviceId;
}
