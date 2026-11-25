package com.manacommunity.travel.mobility.repository;

import com.manacommunity.travel.mobility.model.MobilityDriverDocument;
import com.manacommunity.travel.mobility.model.MobilityDocumentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MobilityDriverDocumentRepository extends JpaRepository<MobilityDriverDocument, Long> {

    List<MobilityDriverDocument> findByDriverId(Long driverId);

    Page<MobilityDriverDocument> findByStatus(MobilityDocumentStatus status, Pageable pageable);
}
