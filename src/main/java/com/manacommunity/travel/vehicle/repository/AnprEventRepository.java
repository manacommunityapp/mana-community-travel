package com.manacommunity.travel.vehicle.repository;

import com.manacommunity.travel.vehicle.entity.AnprEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnprEventRepository extends JpaRepository<AnprEvent, Long> {
    List<AnprEvent> findByCommunityIdOrderByTimestampDesc(Long communityId);
}
