package com.smartbuilding.dto.request;

import com.smartbuilding.enums.DeviceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class DeviceRequest {
    @NotBlank
    private String name;

    @NotNull
    private DeviceType type;

    @NotNull
    private UUID roomId;
}
