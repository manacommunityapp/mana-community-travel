package com.manacommunity.travel.model;

import com.manacommunity.travel.enums.*;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(schema = "manacommunity", name = "trips")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long communityId;

    @Column(nullable = false)
    private Long organizerUserId;

    private String organizerName;
    private String organizerPhone;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TripType tripType;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String origin;

    @Column(nullable = false)
    private String destination;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    private LocalTime startTime;
    private LocalTime returnTime;

    // Capacity
    @Column(nullable = false)
    @Builder.Default
    private Integer adultCapacity = 0;

    @Builder.Default
    private Integer childCapacity = 0;

    @Builder.Default
    private Integer currentAdultCount = 0;

    @Builder.Default
    private Integer currentChildCount = 0;

    @Builder.Default
    private Integer currentParticipantFamilies = 0;

    @Builder.Default
    private Integer waitlistCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private JoinMode joinMode = JoinMode.ORGANIZER_APPROVAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PricingModel pricingModel = PricingModel.FREE;

    @Builder.Default
    private BigDecimal adultPrice = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal childPrice = BigDecimal.ZERO;

    @Builder.Default
    private Boolean infantFree = true;

    // Refund policy (percentage)
    @Builder.Default
    private Integer refundPolicy7Days = 100;       // 7+ days before → 100%

    @Builder.Default
    private Integer refundPolicy3to7Days = 75;     // 3–7 days before → 75%

    @Builder.Default
    private Integer refundPolicyUnder3Days = 0;    // <3 days before → 0%

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TripStatus status = TripStatus.DRAFT;

    private String coverImageUrl;
    private String visibility;   // ALL, TOWER, FLAT_TYPE, etc.
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String emergencyNotes;

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TripItineraryItem> itinerary = new ArrayList<>();

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TripTransport> transports = new ArrayList<>();

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TripCostBreakdown> costBreakdowns = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
