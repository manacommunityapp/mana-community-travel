package com.manacommunity.travel.model;

import com.manacommunity.travel.enums.ParticipantStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(schema = "manacommunity", name = "trip_participants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long tripId;

    @Column(nullable = false)
    private Long communityId;

    @Column(nullable = false)
    private Long userId;

    private String userName;
    private String flatNumber;
    private String tower;
    private String contactPhone;

    @Builder.Default
    private Integer adultCount = 1;

    @Builder.Default
    private Integer childCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ParticipantStatus status = ParticipantStatus.REQUESTED;

    // Boarding pass
    private String boardingPassRef;         // e.g. TP-1024-A204
    private String boardingPassQrCodeBase64;

    private LocalDateTime departureCheckedInAt;
    private LocalDateTime returnCheckedInAt;

    // Waitlist
    private Integer waitlistPosition;

    // Payment
    private LocalDateTime paidAt;
    private String paymentTransactionId;
    private BigDecimal amountPaid;
    private BigDecimal refundAmount;

    private LocalDateTime joinedAt;
    private LocalDateTime cancelledAt;
    private String cancellationReason;

    @OneToMany(mappedBy = "participant", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<TripFamilyMember> familyMembers = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;
}
