package com.manacommunity.travel.dto;

import com.manacommunity.travel.enums.MemberType;
import lombok.Data;

@Data
public class MemberDto {
    private String name;
    private MemberType memberType;
    private String ageGroup;
}
