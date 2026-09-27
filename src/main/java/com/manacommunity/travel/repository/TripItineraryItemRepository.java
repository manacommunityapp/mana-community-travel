package com.manacommunity.travel.repository;

import com.manacommunity.travel.model.TripItineraryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripItineraryItemRepository extends JpaRepository<TripItineraryItem, Long> {
    List<TripItineraryItem> findByTripIdOrderBySortOrderAsc(Long tripId);
    void deleteByTripId(Long tripId);
}
