package com.manacommunity.travel.dto;

import com.manacommunity.travel.enums.TripStatus;
import com.manacommunity.travel.enums.TripType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class TripSummaryResponse {
    private Long id;
    private String title;
    private TripType tripType;
    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer currentParticipantFamilies;
    private Integer adultCapacity;
    private BigDecimal adultPrice;
    private TripStatus status;
    private String coverImageUrl;
    private String organizerName;
}
