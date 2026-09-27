package com.manacommunity.travel.controller;

import com.manacommunity.travel.model.TripWaitlist;
import com.manacommunity.travel.repository.TripWaitlistRepository;
import com.manacommunity.travel.service.TripCapacityBookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/travel/waitlist")
@RequiredArgsConstructor
public class TripWaitlistController {

    private final TripCapacityBookingService bookingService;
    private final TripWaitlistRepository waitlistRepository;

    @GetMapping("/trip/{tripId}")
    public ResponseEntity<List<TripWaitlist>> getWaitlist(@PathVariable Long tripId) {
        return ResponseEntity.ok(waitlistRepository.findByTripIdOrderByQueuePositionAsc(tripId));
    }

    @PostMapping("/trip/{tripId}/join")
    public ResponseEntity<TripWaitlist> joinWaitlist(
            @PathVariable Long tripId,
            @RequestParam Long userId,
            @RequestParam(defaultValue = "302") String flatNumber,
            @RequestParam(defaultValue = "1") int count) {
        return ResponseEntity.ok(bookingService.joinWaitlist(tripId, userId, flatNumber, count));
    }
}
