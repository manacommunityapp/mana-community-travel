package com.manacommunity.travel.controller;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.travel.dto.*;
import com.manacommunity.travel.service.TripService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @PostMapping
    public ResponseEntity<TripResponse> createTrip(
            @RequestBody CreateTripRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        Long userId = principal.getId();
        String name = principal.getAppUser().getFullName();
        String phone = principal.getAppUser().getPhone();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tripService.createTrip(req, userId, name, phone, communityId));
    }

    @GetMapping
    public ResponseEntity<Page<TripSummaryResponse>> getTrips(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(tripService.getTrips(communityId, pageable));
    }

    @GetMapping("/{tripId}")
    public ResponseEntity<TripResponse> getTripById(
            @PathVariable Long tripId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(tripService.getTripById(tripId, communityId));
    }

    @GetMapping("/my-organized")
    public ResponseEntity<List<TripSummaryResponse>> getMyOrganizedTrips(
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(tripService.getMyOrganizedTrips(principal.getId(), communityId));
    }

    @PutMapping("/{tripId}")
    public ResponseEntity<TripResponse> updateTrip(
            @PathVariable Long tripId,
            @RequestBody CreateTripRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(tripService.updateTrip(tripId, req, principal.getId(), communityId));
    }

    @PostMapping("/{tripId}/publish")
    public ResponseEntity<TripResponse> publishTrip(
            @PathVariable Long tripId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(tripService.publishTrip(tripId, principal.getId(), communityId));
    }

    @PostMapping("/{tripId}/cancel")
    public ResponseEntity<TripResponse> cancelTrip(
            @PathVariable Long tripId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(tripService.cancelTrip(tripId, principal.getId(), communityId));
    }

    @PostMapping("/{tripId}/join")
    public ResponseEntity<ParticipantResponse> joinTrip(
            @PathVariable Long tripId,
            @RequestBody JoinTripRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tripService.joinTrip(tripId, req, principal.getId(),
                        principal.getAppUser().getFullName(),
                        principal.getAppUser().getPhone(), communityId));
    }

    @PostMapping("/{tripId}/leave")
    public ResponseEntity<ParticipantResponse> leaveTrip(
            @PathVariable Long tripId,
            @RequestBody(required = false) CancelTripParticipantRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        String reason = req != null ? req.getReason() : null;
        return ResponseEntity.ok(tripService.leaveTrip(tripId, principal.getId(), reason, communityId));
    }

    @PostMapping("/{tripId}/participants/{participantId}/decision")
    public ResponseEntity<ParticipantResponse> approveOrReject(
            @PathVariable Long tripId,
            @PathVariable Long participantId,
            @RequestBody TripApprovalRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(tripService.approveOrReject(tripId, participantId, req, principal.getId(), communityId));
    }
}
