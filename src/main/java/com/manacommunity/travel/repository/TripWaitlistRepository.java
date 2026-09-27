package com.manacommunity.travel.repository;

import com.manacommunity.travel.enums.WaitlistStatus;
import com.manacommunity.travel.model.TripWaitlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripWaitlistRepository extends JpaRepository<TripWaitlist, Long> {
    List<TripWaitlist> findByTripIdOrderByQueuePositionAsc(Long tripId);
    List<TripWaitlist> findByTripIdAndStatusOrderByQueuePositionAsc(Long tripId, WaitlistStatus status);
    Optional<TripWaitlist> findByTripIdAndUserId(Long tripId, Long userId);
    int countByTripIdAndStatus(Long tripId, WaitlistStatus status);
}
