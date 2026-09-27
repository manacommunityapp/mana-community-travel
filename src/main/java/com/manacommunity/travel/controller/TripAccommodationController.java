package com.manacommunity.travel.controller;

import com.manacommunity.travel.model.TripHotel;
import com.manacommunity.travel.model.TripRoomAssignment;
import com.manacommunity.travel.repository.TripHotelRepository;
import com.manacommunity.travel.repository.TripRoomAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/travel/accommodation")
@RequiredArgsConstructor
public class TripAccommodationController {

    private final TripHotelRepository hotelRepository;
    private final TripRoomAssignmentRepository roomAssignmentRepository;

    @GetMapping("/trip/{tripId}/hotels")
    public ResponseEntity<List<TripHotel>> getHotels(@PathVariable Long tripId) {
        return ResponseEntity.ok(hotelRepository.findByTripId(tripId));
    }

    @PostMapping("/trip/{tripId}/hotels")
    public ResponseEntity<TripHotel> addHotel(@PathVariable Long tripId, @RequestBody TripHotel hotel) {
        hotel.setTripId(tripId);
        return ResponseEntity.ok(hotelRepository.save(hotel));
    }

    @GetMapping("/trip/{tripId}/rooms")
    public ResponseEntity<List<TripRoomAssignment>> getRoomAssignments(@PathVariable Long tripId) {
        return ResponseEntity.ok(roomAssignmentRepository.findByTripId(tripId));
    }

    @PostMapping("/trip/{tripId}/rooms")
    public ResponseEntity<TripRoomAssignment> assignRoom(@PathVariable Long tripId, @RequestBody TripRoomAssignment assignment) {
        assignment.setTripId(tripId);
        return ResponseEntity.ok(roomAssignmentRepository.save(assignment));
    }
}
