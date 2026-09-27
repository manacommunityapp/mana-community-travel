package com.manacommunity.travel.dto;

import com.manacommunity.travel.enums.CheckInType;
import lombok.Data;

@Data
public class CheckInRequest {
    private String boardingPassRef;
    private CheckInType checkInType;
}
