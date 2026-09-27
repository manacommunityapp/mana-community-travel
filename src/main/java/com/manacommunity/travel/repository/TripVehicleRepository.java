package com.manacommunity.travel.repository;

import com.manacommunity.travel.model.TripVehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripVehicleRepository extends JpaRepository<TripVehicle, Long> {
    List<TripVehicle> findByTripId(Long tripId);
}
