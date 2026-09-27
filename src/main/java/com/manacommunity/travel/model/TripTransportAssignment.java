package com.manacommunity.travel.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "trip_transport_assignments", uniqueConstraints = {
    @UniqueConstraint(name = "uq_participant_vehicle", columnNames = {"trip_id", "participant_id"})
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripTransportAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trip_id", nullable = false)
    private Long tripId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private TripVehicle vehicle;

    @Column(name = "participant_id", nullable = false)
    private Long participantId;

    @Column(name = "seat_number", length = 16)
    private String seatNumber;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
