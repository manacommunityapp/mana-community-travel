package com.manacommunity.travel.service;

import com.manacommunity.travel.dto.ItineraryItemDto;
import com.manacommunity.travel.model.Trip;
import com.manacommunity.travel.model.TripItineraryItem;
import com.manacommunity.travel.repository.TripItineraryItemRepository;
import com.manacommunity.travel.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripItineraryService {

    private final TripRepository tripRepository;
    private final TripItineraryItemRepository itineraryItemRepository;

    @Transactional
    public List<ItineraryItemDto> replaceItinerary(Long tripId, List<ItineraryItemDto> items, Long communityId) {
        Trip trip = tripRepository.findById(tripId)
                .filter(t -> t.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));

        itineraryItemRepository.deleteByTripId(tripId);

        List<TripItineraryItem> saved = items.stream().map(dto -> TripItineraryItem.builder()
                .trip(trip)
                .time(dto.getTime())
                .location(dto.getLocation())
                .activity(dto.getActivity())
                .durationMinutes(dto.getDurationMinutes())
                .notes(dto.getNotes())
                .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
                .build()).collect(Collectors.toList());

        return itineraryItemRepository.saveAll(saved).stream().map(i -> {
            ItineraryItemDto d = new ItineraryItemDto();
            d.setTime(i.getTime());
            d.setLocation(i.getLocation());
            d.setActivity(i.getActivity());
            d.setDurationMinutes(i.getDurationMinutes());
            d.setNotes(i.getNotes());
            d.setSortOrder(i.getSortOrder());
            return d;
        }).collect(Collectors.toList());
    }

    public List<ItineraryItemDto> getItinerary(Long tripId, Long communityId) {
        tripRepository.findById(tripId).filter(t -> t.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));

        return itineraryItemRepository.findByTripIdOrderBySortOrderAsc(tripId).stream().map(i -> {
            ItineraryItemDto d = new ItineraryItemDto();
            d.setTime(i.getTime());
            d.setLocation(i.getLocation());
            d.setActivity(i.getActivity());
            d.setDurationMinutes(i.getDurationMinutes());
            d.setNotes(i.getNotes());
            d.setSortOrder(i.getSortOrder());
            return d;
        }).collect(Collectors.toList());
    }
}
