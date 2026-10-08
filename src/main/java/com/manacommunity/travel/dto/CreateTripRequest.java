package com.manacommunity.travel.dto;

import com.manacommunity.travel.enums.JoinMode;
import com.manacommunity.travel.enums.PricingModel;
import com.manacommunity.travel.enums.TripType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class CreateTripRequest {
    private String title;
    private TripType tripType;
    private String description;
    private String origin;
    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime startTime;
    private LocalTime returnTime;
    private Integer adultCapacity;
    private Integer childCapacity;
    private JoinMode joinMode;
    private PricingModel pricingModel;
    private BigDecimal adultPrice;
    private BigDecimal childPrice;
    private Boolean infantFree;
    private Integer refundPolicy7Days;
    private Integer refundPolicy3to7Days;
    private Integer refundPolicyUnder3Days;
    private List<ItineraryItemDto> itinerary;
    private String coverImageUrl;
    private String visibility;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String emergencyNotes;
}
