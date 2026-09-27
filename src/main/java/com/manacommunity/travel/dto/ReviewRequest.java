package com.manacommunity.travel.dto;

import lombok.Data;

@Data
public class ReviewRequest {
    private Integer overallRating;
    private Integer organizationRating;
    private Integer transportRating;
    private Integer accommodationRating;
    private Integer activitiesRating;
    private String comment;
}
