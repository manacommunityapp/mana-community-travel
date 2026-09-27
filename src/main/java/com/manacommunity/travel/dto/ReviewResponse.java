package com.manacommunity.travel.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ReviewResponse {
    private Long id;
    private Long tripId;
    private Long userId;
    private String userName;
    private Integer overallRating;
    private Integer organizationRating;
    private Integer transportRating;
    private Integer accommodationRating;
    private Integer activitiesRating;
    private String comment;
    private LocalDateTime createdAt;
}
