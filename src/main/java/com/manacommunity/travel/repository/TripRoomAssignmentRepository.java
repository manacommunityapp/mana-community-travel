package com.manacommunity.travel.repository;

import com.manacommunity.travel.model.TripRoomAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripRoomAssignmentRepository extends JpaRepository<TripRoomAssignment, Long> {
    List<TripRoomAssignment> findByTripId(Long tripId);
    List<TripRoomAssignment> findByHotelId(Long hotelId);
}
