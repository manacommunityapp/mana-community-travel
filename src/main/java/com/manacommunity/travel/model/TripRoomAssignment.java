package com.manacommunity.travel.model;

import com.manacommunity.travel.enums.RoomType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "trip_room_assignments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripRoomAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hotel_id", nullable = false)
    private TripHotel hotel;

    @Column(name = "trip_id", nullable = false)
    private Long tripId;

    @Column(name = "room_number", length = 32, nullable = false)
    private String roomNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "room_type", length = 32, nullable = false)
    private RoomType roomType;

    @Column(name = "participant_ids", length = 256) // Comma-separated participant IDs
    private String participantIds;

    @Column(name = "occupant_names", length = 512)
    private String occupantNames;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
