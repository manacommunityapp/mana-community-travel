package com.manacommunity.travel.service;

import com.manacommunity.travel.dto.CostBreakdownDto;
import com.manacommunity.travel.dto.TransportDto;
import com.manacommunity.travel.model.Trip;
import com.manacommunity.travel.model.TripCostBreakdown;
import com.manacommunity.travel.model.TripTransport;
import com.manacommunity.travel.repository.TripCostBreakdownRepository;
import com.manacommunity.travel.repository.TripRepository;
import com.manacommunity.travel.repository.TripTransportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripTransportService {

    private final TripRepository tripRepository;
    private final TripTransportRepository transportRepository;
    private final TripCostBreakdownRepository costBreakdownRepository;

    // ─── TRANSPORT ───────────────────────────────────────────────────────────

    @Transactional
    public TransportDto addTransport(Long tripId, TransportDto dto, Long communityId) {
        Trip trip = tripRepository.findById(tripId)
                .filter(t -> t.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));

        TripTransport transport = TripTransport.builder()
                .trip(trip)
                .vehicleType(dto.getVehicleType())
                .totalSeats(dto.getTotalSeats() != null ? dto.getTotalSeats() : 0)
                .occupiedSeats(dto.getOccupiedSeats() != null ? dto.getOccupiedSeats() : 0)
                .driverName(dto.getDriverName())
                .driverPhone(dto.getDriverPhone())
                .pickupLocation(dto.getPickupLocation())
                .pickupTime(dto.getPickupTime())
                .providerName(dto.getProviderName())
                .vehicleNumber(dto.getVehicleNumber())
                .notes(dto.getNotes())
                .build();

        TripTransport saved = transportRepository.save(transport);
        return mapTransport(saved);
    }

    @Transactional
    public void deleteTransport(Long tripId, Long transportId, Long communityId) {
        tripRepository.findById(tripId).filter(t -> t.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));
        transportRepository.deleteById(transportId);
    }

    public List<TransportDto> getTransports(Long tripId, Long communityId) {
        tripRepository.findById(tripId).filter(t -> t.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));
        return transportRepository.findByTripId(tripId).stream().map(this::mapTransport).collect(Collectors.toList());
    }

    // ─── COST BREAKDOWN ──────────────────────────────────────────────────────

    @Transactional
    public CostBreakdownDto addCostBreakdown(Long tripId, CostBreakdownDto dto, Long communityId) {
        Trip trip = tripRepository.findById(tripId)
                .filter(t -> t.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));

        TripCostBreakdown breakdown = TripCostBreakdown.builder()
                .trip(trip)
                .category(dto.getCategory())
                .amount(dto.getAmount())
                .notes(dto.getNotes())
                .build();

        TripCostBreakdown saved = costBreakdownRepository.save(breakdown);
        return CostBreakdownDto.builder()
                .id(saved.getId())
                .category(saved.getCategory())
                .amount(saved.getAmount())
                .notes(saved.getNotes())
                .build();
    }

    @Transactional
    public void deleteCostBreakdown(Long tripId, Long breakdownId, Long communityId) {
        tripRepository.findById(tripId).filter(t -> t.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));
        costBreakdownRepository.deleteById(breakdownId);
    }

    public List<CostBreakdownDto> getCostBreakdowns(Long tripId, Long communityId) {
        tripRepository.findById(tripId).filter(t -> t.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));
        return costBreakdownRepository.findByTripId(tripId).stream().map(c -> CostBreakdownDto.builder()
                .id(c.getId()).category(c.getCategory()).amount(c.getAmount()).notes(c.getNotes())
                .build()).collect(Collectors.toList());
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────

    private TransportDto mapTransport(TripTransport t) {
        return TransportDto.builder()
                .id(t.getId())
                .vehicleType(t.getVehicleType())
                .totalSeats(t.getTotalSeats())
                .occupiedSeats(t.getOccupiedSeats())
                .driverName(t.getDriverName())
                .driverPhone(t.getDriverPhone())
                .pickupLocation(t.getPickupLocation())
                .pickupTime(t.getPickupTime())
                .providerName(t.getProviderName())
                .vehicleNumber(t.getVehicleNumber())
                .notes(t.getNotes())
                .build();
    }
}
