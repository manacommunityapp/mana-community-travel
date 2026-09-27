package com.manacommunity.travel.dto;

import lombok.Data;

import java.time.LocalTime;

@Data
public class ItineraryItemDto {
    private LocalTime time;
    private String location;
    private String activity;
    private Integer durationMinutes;
    private String notes;
    private Integer sortOrder;
}
