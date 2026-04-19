package com.smartbuilding.dto.response;

import com.smartbuilding.enums.FeedbackCategory;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class FeedbackResponse {
    private UUID id;
    private Integer rating;
    private FeedbackCategory category;
    private Boolean anonymous;
    private String comment;
    private UUID userId;
    private String userName;
    private LocalDateTime createdAt;
}
