package com.manacommunity.travel.repository;

import com.manacommunity.travel.enums.ParticipantStatus;
import com.manacommunity.travel.model.TripParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripParticipantRepository extends JpaRepository<TripParticipant, Long> {

    Optional<TripParticipant> findByTripIdAndUserId(Long tripId, Long userId);

    Optional<TripParticipant> findByBoardingPassRef(String boardingPassRef);

    List<TripParticipant> findByTripIdAndStatus(Long tripId, ParticipantStatus status);

    List<TripParticipant> findByTripIdAndStatusIn(Long tripId, List<ParticipantStatus> statuses);

    List<TripParticipant> findByTripIdAndWaitlistPositionIsNotNullOrderByWaitlistPositionAsc(Long tripId);

    Optional<TripParticipant> findFirstByTripIdAndStatusOrderByWaitlistPositionAsc(Long tripId, ParticipantStatus status);

    List<TripParticipant> findByTripId(Long tripId);

    List<TripParticipant> findByUserIdAndCommunityId(Long userId, Long communityId);
}
