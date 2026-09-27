package com.manacommunity.travel.service;

import com.manacommunity.travel.dto.ReviewRequest;
import com.manacommunity.travel.dto.ReviewResponse;
import com.manacommunity.travel.model.TripReview;
import com.manacommunity.travel.repository.TripReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripReviewService {

    private final TripReviewRepository reviewRepository;

    @Transactional
    public ReviewResponse submitReview(Long tripId, ReviewRequest req, Long userId,
                                       String userName, Long organizerUserId, Long communityId) {
        if (reviewRepository.existsByTripIdAndUserId(tripId, userId)) {
            throw new RuntimeException("You have already reviewed this trip");
        }

        validateRating(req.getOverallRating());
        validateRating(req.getOrganizationRating());
        validateRating(req.getTransportRating());
        validateRating(req.getAccommodationRating());
        validateRating(req.getActivitiesRating());

        TripReview review = TripReview.builder()
                .tripId(tripId)
                .communityId(communityId)
                .userId(userId)
                .userName(userName)
                .organizerUserId(organizerUserId)
                .overallRating(req.getOverallRating())
                .organizationRating(req.getOrganizationRating())
                .transportRating(req.getTransportRating())
                .accommodationRating(req.getAccommodationRating())
                .activitiesRating(req.getActivitiesRating())
                .comment(req.getComment())
                .build();

        TripReview saved = reviewRepository.save(review);
        log.info("Review submitted: tripId={}, userId={}", tripId, userId);
        return mapReview(saved);
    }

    public List<ReviewResponse> getReviews(Long tripId, Long communityId) {
        return reviewRepository.findByTripIdAndCommunityId(tripId, communityId)
                .stream().map(this::mapReview).collect(Collectors.toList());
    }

    private void validateRating(Integer rating) {
        if (rating != null && (rating < 1 || rating > 5)) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }
    }

    private ReviewResponse mapReview(TripReview r) {
        return ReviewResponse.builder()
                .id(r.getId())
                .tripId(r.getTripId())
                .userId(r.getUserId())
                .userName(r.getUserName())
                .overallRating(r.getOverallRating())
                .organizationRating(r.getOrganizationRating())
                .transportRating(r.getTransportRating())
                .accommodationRating(r.getAccommodationRating())
                .activitiesRating(r.getActivitiesRating())
                .comment(r.getComment())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
