package com.manacommunity.travel.mobility.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AcceptRejectOfferRequest {
    @NotNull private Boolean accept;
}
