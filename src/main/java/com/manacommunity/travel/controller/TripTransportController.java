package com.manacommunity.travel.controller;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.travel.dto.CostBreakdownDto;
import com.manacommunity.travel.dto.TransportDto;
import com.manacommunity.travel.service.TripTransportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips/{tripId}/transport")
@RequiredArgsConstructor
public class TripTransportController {

    private final TripTransportService transportService;

    // ─── TRANSPORT ───────────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<TransportDto>> getTransports(
            @PathVariable Long tripId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(transportService.getTransports(tripId, communityId));
    }

    @PostMapping
    public ResponseEntity<TransportDto> addTransport(
            @PathVariable Long tripId,
            @RequestBody TransportDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transportService.addTransport(tripId, dto, communityId));
    }

    @DeleteMapping("/{transportId}")
    public ResponseEntity<Void> deleteTransport(
            @PathVariable Long tripId,
            @PathVariable Long transportId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        transportService.deleteTransport(tripId, transportId, communityId);
        return ResponseEntity.noContent().build();
    }

    // ─── COST BREAKDOWN ──────────────────────────────────────────────────────

    @GetMapping("/costs")
    public ResponseEntity<List<CostBreakdownDto>> getCostBreakdowns(
            @PathVariable Long tripId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(transportService.getCostBreakdowns(tripId, communityId));
    }

    @PostMapping("/costs")
    public ResponseEntity<CostBreakdownDto> addCostBreakdown(
            @PathVariable Long tripId,
            @RequestBody CostBreakdownDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transportService.addCostBreakdown(tripId, dto, communityId));
    }

    @DeleteMapping("/costs/{breakdownId}")
    public ResponseEntity<Void> deleteCostBreakdown(
            @PathVariable Long tripId,
            @PathVariable Long breakdownId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        transportService.deleteCostBreakdown(tripId, breakdownId, communityId);
        return ResponseEntity.noContent().build();
    }
}
