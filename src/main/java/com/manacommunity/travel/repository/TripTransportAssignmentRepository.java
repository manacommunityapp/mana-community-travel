package com.manacommunity.travel.repository;

import com.manacommunity.travel.model.TripTransportAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripTransportAssignmentRepository extends JpaRepository<TripTransportAssignment, Long> {
    List<TripTransportAssignment> findByTripId(Long tripId);
    List<TripTransportAssignment> findByVehicleId(Long vehicleId);
    Optional<TripTransportAssignment> findByTripIdAndParticipantId(Long tripId, Long participantId);
}
