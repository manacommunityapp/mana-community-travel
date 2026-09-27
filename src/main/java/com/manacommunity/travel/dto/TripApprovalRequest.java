package com.manacommunity.travel.dto;

import lombok.Data;

@Data
public class TripApprovalRequest {
    private Boolean approve;   // true = approve, false = reject
    private String message;
}
