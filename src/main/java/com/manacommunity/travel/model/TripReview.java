package com.manacommunity.travel.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(schema = "manacommunity", name = "trip_reviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripReview {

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

    private Long organizerUserId;

    // Ratings 1-5
    private Integer overallRating;
    private Integer organizationRating;
    private Integer transportRating;
    private Integer accommodationRating;
    private Integer activitiesRating;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
