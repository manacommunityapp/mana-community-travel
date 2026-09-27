package com.manacommunity.travel.repository;

import com.manacommunity.travel.enums.CheckInType;
import com.manacommunity.travel.model.TripCheckInLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripCheckInLogRepository extends JpaRepository<TripCheckInLog, Long> {
    List<TripCheckInLog> findByTripId(Long tripId);
    Optional<TripCheckInLog> findByParticipantIdAndCheckInType(Long participantId, CheckInType checkInType);
    boolean existsByParticipantIdAndCheckInType(Long participantId, CheckInType checkInType);
}
