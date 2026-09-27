package com.manacommunity.travel.controller;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.travel.dto.ItineraryItemDto;
import com.manacommunity.travel.service.TripItineraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips/{tripId}/itinerary")
@RequiredArgsConstructor
public class TripItineraryController {

    private final TripItineraryService itineraryService;

    @GetMapping
    public ResponseEntity<List<ItineraryItemDto>> getItinerary(
            @PathVariable Long tripId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(itineraryService.getItinerary(tripId, communityId));
    }

    @PutMapping
    public ResponseEntity<List<ItineraryItemDto>> replaceItinerary(
            @PathVariable Long tripId,
            @RequestBody List<ItineraryItemDto> items,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(itineraryService.replaceItinerary(tripId, items, communityId));
    }
}
