package com.smartbuilding.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class RoomRequest {
    @NotBlank
    private String name;

    @NotNull
    private Integer floor;

    @NotNull
    private UUID buildingId;
}
