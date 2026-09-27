package com.manacommunity.travel.repository;

import com.manacommunity.travel.model.TripDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripDocumentRepository extends JpaRepository<TripDocument, Long> {
    List<TripDocument> findByTripIdAndCommunityId(Long tripId, Long communityId);
}
