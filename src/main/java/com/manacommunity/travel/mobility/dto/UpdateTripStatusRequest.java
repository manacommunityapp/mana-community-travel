package com.manacommunity.travel.mobility.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateTripStatusRequest {
    @NotBlank private String status;
}
