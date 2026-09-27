package com.manacommunity.travel.repository;

import com.manacommunity.travel.model.TripFamilyMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripFamilyMemberRepository extends JpaRepository<TripFamilyMember, Long> {
    List<TripFamilyMember> findByParticipantId(Long participantId);
}
