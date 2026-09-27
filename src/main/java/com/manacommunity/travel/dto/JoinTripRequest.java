package com.manacommunity.travel.dto;

import lombok.Data;

import java.util.List;

@Data
public class JoinTripRequest {
    private String flatNumber;
    private String tower;
    private String contactPhone;
    private Integer adultCount;
    private Integer childCount;
    private List<MemberDto> familyMembers;
}
