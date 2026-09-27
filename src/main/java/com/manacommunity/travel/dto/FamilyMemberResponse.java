package com.manacommunity.travel.dto;

import com.manacommunity.travel.enums.MemberType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FamilyMemberResponse {
    private Long id;
    private String name;
    private MemberType memberType;
    private String ageGroup;
    private String boardingPassRef;
}
