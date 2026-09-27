package com.manacommunity.travel.repository;

import com.manacommunity.travel.model.TripTransport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripTransportRepository extends JpaRepository<TripTransport, Long> {
    List<TripTransport> findByTripId(Long tripId);
    void deleteByTripId(Long tripId);
}
