package com.manacommunity.travel.controller;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.travel.dto.ReviewRequest;
import com.manacommunity.travel.dto.ReviewResponse;
import com.manacommunity.travel.repository.TripRepository;
import com.manacommunity.travel.service.TripReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips/{tripId}/reviews")
@RequiredArgsConstructor
public class TripReviewController {

    private final TripReviewService reviewService;
    private final TripRepository tripRepository;

    @PostMapping
    public ResponseEntity<ReviewResponse> submitReview(
            @PathVariable Long tripId,
            @RequestBody ReviewRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        // Resolve organizer from trip
        Long organizerUserId = tripRepository.findById(tripId)
                .map(t -> t.getOrganizerUserId())
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.submitReview(tripId, req, principal.getId(),
                        principal.getAppUser().getFullName(), organizerUserId, communityId));
    }

    @GetMapping
    public ResponseEntity<List<ReviewResponse>> getReviews(
            @PathVariable Long tripId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(reviewService.getReviews(tripId, communityId));
    }
}
