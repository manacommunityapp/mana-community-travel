package com.manacommunity.travel.mobility.repository;

import com.manacommunity.travel.mobility.model.MobilityVehicle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MobilityVehicleRepository extends JpaRepository<MobilityVehicle, Long> {

    List<MobilityVehicle> findByDriverIdAndActiveTrue(Long driverId);
}
