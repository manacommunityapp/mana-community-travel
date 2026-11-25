package com.manacommunity.travel.vehicle.repository;

import com.manacommunity.travel.vehicle.entity.VehicleRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VehicleRegistrationRepository extends JpaRepository<VehicleRegistration, Long> {
    List<VehicleRegistration> findByOwnerIdAndStatus(Long ownerId, String status);
    boolean existsByPlateNumberAndCommunityId(String plateNumber, Long communityId);
}
