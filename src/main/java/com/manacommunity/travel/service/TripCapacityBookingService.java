package com.manacommunity.travel.service;

import com.manacommunity.travel.enums.ParticipantStatus;
import com.manacommunity.travel.enums.WaitlistStatus;
import com.manacommunity.travel.model.Trip;
import com.manacommunity.travel.model.TripParticipant;
import com.manacommunity.travel.model.TripWaitlist;
import com.manacommunity.travel.repository.TripParticipantRepository;
import com.manacommunity.travel.repository.TripRepository;
import com.manacommunity.travel.repository.TripWaitlistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripCapacityBookingService {

    private final TripRepository tripRepository;
    private final TripParticipantRepository participantRepository;
    private final TripWaitlistRepository waitlistRepository;

    @Transactional
    public TripWaitlist joinWaitlist(Long tripId, Long userId, String flatNumber, int count) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found: " + tripId));

        int currentQueueSize = waitlistRepository.countByTripIdAndStatus(tripId, WaitlistStatus.QUEUED);
        int position = currentQueueSize + 1;

        TripWaitlist waitlist = TripWaitlist.builder()
                .tripId(tripId)
                .userId(userId)
                .flatNumber(flatNumber)
                .participantCount(count)
                .queuePosition(position)
                .status(WaitlistStatus.QUEUED)
                .build();

        log.info("User {} joined waitlist for trip {} at queue position {}", userId, tripId, position);
        return waitlistRepository.save(waitlist);
    }

    @Transactional
    public void handleParticipantCancellation(Long tripId, Long participantId) {
        TripParticipant participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new IllegalArgumentException("Participant not found: " + participantId));

        participant.setStatus(ParticipantStatus.CANCELLED);
        participantRepository.save(participant);

        Trip trip = tripRepository.findById(tripId).orElse(null);
        if (trip != null && trip.getCurrentAdultCount() != null && trip.getCurrentAdultCount() > 0) {
            int adults = participant.getAdultCount() != null ? participant.getAdultCount() : 1;
            int children = participant.getChildCount() != null ? participant.getChildCount() : 0;
            trip.setCurrentAdultCount(Math.max(0, trip.getCurrentAdultCount() - adults));
            if (trip.getCurrentChildCount() != null) {
                trip.setCurrentChildCount(Math.max(0, trip.getCurrentChildCount() - children));
            }
            tripRepository.save(trip);
        }

        // Promote next queued person from waitlist
        List<TripWaitlist> queue = waitlistRepository.findByTripIdAndStatusOrderByQueuePositionAsc(tripId, WaitlistStatus.QUEUED);
        if (!queue.isEmpty()) {
            TripWaitlist nextInLine = queue.get(0);
            nextInLine.setStatus(WaitlistStatus.SEAT_OFFERED);
            nextInLine.setOfferExpiresAt(LocalDateTime.now().plusHours(24));
            waitlistRepository.save(nextInLine);
            log.info("Promoted user {} from waitlist for trip {} with 24h offer window", nextInLine.getUserId(), tripId);
        }
    }
}
