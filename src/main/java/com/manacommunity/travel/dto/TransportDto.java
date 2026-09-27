package com.manacommunity.travel.dto;

import com.manacommunity.travel.enums.TransportType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalTime;

@Data
@Builder
public class TransportDto {
    private Long id;
    private TransportType vehicleType;
    private Integer totalSeats;
    private Integer occupiedSeats;
    private String driverName;
    private String driverPhone;
    private String pickupLocation;
    private LocalTime pickupTime;
    private String providerName;
    private String vehicleNumber;
    private String notes;
}
