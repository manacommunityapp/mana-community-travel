package com.manacommunity.travel.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "trip_hotels")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripHotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trip_id", nullable = false)
    private Long tripId;

    @Column(name = "hotel_name", length = 128, nullable = false)
    private String hotelName;

    @Column(name = "address", length = 256)
    private String address;

    @Column(name = "contact_phone", length = 32)
    private String contactPhone;

    @Column(name = "check_in_time", length = 32)
    private String checkInTime;

    @Column(name = "check_out_time", length = 32)
    private String checkOutTime;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
