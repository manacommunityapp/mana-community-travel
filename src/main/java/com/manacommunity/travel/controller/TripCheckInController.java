package com.manacommunity.travel.controller;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.travel.dto.CheckInRequest;
import com.manacommunity.travel.dto.CheckInStatusResponse;
import com.manacommunity.travel.dto.ParticipantResponse;
import com.manacommunity.travel.service.TripCheckInService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trips/{tripId}/checkin")
@RequiredArgsConstructor
public class TripCheckInController {

    private final TripCheckInService checkInService;

    @PostMapping("/scan")
    public ResponseEntity<ParticipantResponse> scan(
            @PathVariable Long tripId,
            @RequestBody CheckInRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(checkInService.scanCheckIn(tripId, req, principal.getId(), communityId));
    }

    @GetMapping("/status")
    public ResponseEntity<CheckInStatusResponse> status(
            @PathVariable Long tripId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(checkInService.getCheckInStatus(tripId, communityId));
    }
}
