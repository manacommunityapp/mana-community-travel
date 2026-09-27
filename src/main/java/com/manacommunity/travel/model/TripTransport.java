package com.manacommunity.travel.model;

import com.manacommunity.travel.enums.TransportType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(schema = "manacommunity", name = "trip_transports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripTransport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransportType vehicleType;

    @Builder.Default
    private Integer totalSeats = 0;

    @Builder.Default
    private Integer occupiedSeats = 0;

    private String driverName;
    private String driverPhone;
    private String pickupLocation;
    private LocalTime pickupTime;
    private String providerName;
    private String vehicleNumber;
    private String notes;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
