package com.smartbuilding.dto.request;

import com.smartbuilding.enums.FeedbackCategory;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FeedbackRequest {
    @NotNull
    @Min(1)
    @Max(5)
    private Integer rating;

    @NotNull
    private FeedbackCategory category;

    @NotNull
    private Boolean anonymous;

    private String comment;
}
