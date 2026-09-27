package com.manacommunity.travel.controller;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.travel.dto.ParticipantResponse;
import com.manacommunity.travel.enums.ParticipantStatus;
import com.manacommunity.travel.model.TripParticipant;
import com.manacommunity.travel.repository.TripParticipantRepository;
import com.manacommunity.travel.service.TripService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/trips/{tripId}/participants")
@RequiredArgsConstructor
public class TripParticipantController {

    private final TripParticipantRepository participantRepository;
    private final TripService tripService;

    @GetMapping
    public ResponseEntity<List<ParticipantResponse>> getParticipants(
            @PathVariable Long tripId,
            @RequestParam(required = false) ParticipantStatus status,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        List<TripParticipant> participants;
        if (status != null) {
            participants = participantRepository.findByTripIdAndStatus(tripId, status);
        } else {
            participants = participantRepository.findByTripId(tripId);
        }
        List<ParticipantResponse> response = participants.stream()
                .filter(p -> p.getCommunityId().equals(communityId))
                .map(tripService::mapParticipant)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<ParticipantResponse> getMyParticipation(
            @PathVariable Long tripId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        TripParticipant p = participantRepository.findByTripIdAndUserId(tripId, principal.getId())
                .filter(part -> part.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("You have not joined this trip"));
        return ResponseEntity.ok(tripService.mapParticipant(p));
    }

    @GetMapping("/my-trips")
    public ResponseEntity<List<ParticipantResponse>> getMyTrips(
            @PathVariable Long tripId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        List<ParticipantResponse> response = participantRepository.findByUserIdAndCommunityId(principal.getId(), communityId)
                .stream().map(tripService::mapParticipant).collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }
}
