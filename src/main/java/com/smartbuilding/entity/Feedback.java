package com.smartbuilding.entity;

import com.smartbuilding.enums.FeedbackCategory;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "feedbacks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Feedback extends BaseEntity {

    @Column(nullable = false)
    private Integer rating; // 1-5, will be a select in frontend

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FeedbackCategory category; // radio button in frontend

    @Column(nullable = false)
    private Boolean anonymous = false; // checkbox in frontend

    @Column(columnDefinition = "TEXT")
    private String comment; // text area in frontend

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
