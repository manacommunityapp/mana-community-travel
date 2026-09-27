package com.manacommunity.travel.repository;

import com.manacommunity.travel.model.TripHotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripHotelRepository extends JpaRepository<TripHotel, Long> {
    List<TripHotel> findByTripId(Long tripId);
}
