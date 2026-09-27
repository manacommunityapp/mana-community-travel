package com.manacommunity.travel.dto;

import com.manacommunity.travel.enums.ParticipantStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ParticipantResponse {
    private Long id;
    private Long tripId;
    private Long userId;
    private String userName;
    private String flatNumber;
    private String tower;
    private String contactPhone;
    private Integer adultCount;
    private Integer childCount;
    private ParticipantStatus status;
    private String boardingPassRef;
    private String boardingPassQrCodeBase64;
    private LocalDateTime departureCheckedInAt;
    private LocalDateTime returnCheckedInAt;
    private Integer waitlistPosition;
    private LocalDateTime paidAt;
    private String paymentTransactionId;
    private BigDecimal amountPaid;
    private BigDecimal refundAmount;
    private LocalDateTime joinedAt;
    private LocalDateTime cancelledAt;
    private String cancellationReason;
    private List<FamilyMemberResponse> familyMembers;
    private LocalDateTime createdAt;
}
