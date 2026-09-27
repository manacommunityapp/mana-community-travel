package com.manacommunity.travel.repository;

import com.manacommunity.travel.model.TripCostBreakdown;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripCostBreakdownRepository extends JpaRepository<TripCostBreakdown, Long> {
    List<TripCostBreakdown> findByTripId(Long tripId);
    void deleteByTripId(Long tripId);
}
