package com.manacommunity.travel.repository;

import com.manacommunity.travel.model.TripReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripReviewRepository extends JpaRepository<TripReview, Long> {
    List<TripReview> findByTripIdAndCommunityId(Long tripId, Long communityId);
    Optional<TripReview> findByTripIdAndUserId(Long tripId, Long userId);
    boolean existsByTripIdAndUserId(Long tripId, Long userId);
}
