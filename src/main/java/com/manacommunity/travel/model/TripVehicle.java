package com.manacommunity.travel.model;

import com.manacommunity.travel.enums.TransportType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "trip_vehicles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripVehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trip_id", nullable = false)
    private Long tripId;

    @Column(name = "vehicle_label", length = 64, nullable = false)
    private String vehicleLabel; // e.g. "Bus 1 - AC Volvo", "Tempo Traveller 2"

    @Enumerated(EnumType.STRING)
    @Column(name = "transport_type", length = 32, nullable = false)
    private TransportType transportType;

    @Column(name = "vehicle_number", length = 32)
    private String vehicleNumber;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "driver_name", length = 128)
    private String driverName;

    @Column(name = "driver_phone", length = 32)
    private String driverPhone;

    @Column(name = "pickup_point", length = 256)
    private String pickupPoint;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
