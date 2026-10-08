package com.manacommunity.travel.dto;

import com.manacommunity.travel.enums.JoinMode;
import com.manacommunity.travel.enums.PricingModel;
import com.manacommunity.travel.enums.TripStatus;
import com.manacommunity.travel.enums.TripType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
public class TripResponse {
    private Long id;
    private Long communityId;
    private Long organizerUserId;
    private String organizerName;
    private String organizerPhone;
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
    private Integer currentAdultCount;
    private Integer currentChildCount;
    private Integer currentParticipantFamilies;
    private Integer waitlistCount;
    private JoinMode joinMode;
    private PricingModel pricingModel;
    private BigDecimal adultPrice;
    private BigDecimal childPrice;
    private Boolean infantFree;
    private Integer refundPolicy7Days;
    private Integer refundPolicy3to7Days;
    private Integer refundPolicyUnder3Days;
    private TripStatus status;
    private String coverImageUrl;
    private String visibility;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String emergencyNotes;
    private List<ItineraryItemDto> itinerary;
    private List<TransportDto> transports;
    private List<CostBreakdownDto> costBreakdowns;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
