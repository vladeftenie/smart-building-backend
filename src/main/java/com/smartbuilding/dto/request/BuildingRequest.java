package com.smartbuilding.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BuildingRequest {
    @NotBlank
    private String name;

    @NotBlank
    private String address;

    private String description;
}
