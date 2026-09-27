package com.manacommunity.travel.repository;

import com.manacommunity.travel.enums.TripStatus;
import com.manacommunity.travel.enums.TripType;
import com.manacommunity.travel.model.Trip;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Trip t WHERE t.id = :id")
    Optional<Trip> findByIdWithLock(@Param("id") Long id);

    Page<Trip> findByCommunityIdAndStatusIn(Long communityId, List<TripStatus> statuses, Pageable pageable);

    Page<Trip> findByCommunityIdAndStatusInAndTripType(Long communityId, List<TripStatus> statuses, TripType tripType, Pageable pageable);

    Page<Trip> findByCommunityIdAndStatusInAndStartDateBetween(
            Long communityId, List<TripStatus> statuses, LocalDate from, LocalDate to, Pageable pageable);

    List<Trip> findByOrganizerUserIdAndCommunityId(Long organizerUserId, Long communityId);
}
