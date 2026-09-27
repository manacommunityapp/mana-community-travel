package com.manacommunity.travel.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CheckInStatusResponse {
    private Long tripId;
    private Integer totalParticipants;
    private Integer confirmedCount;
    private Integer departureCheckedIn;
    private Integer notArrived;          // confirmed but not checked in (departure)
    private Integer returnCheckedIn;
    private Integer missing;             // departed but not returned
}
