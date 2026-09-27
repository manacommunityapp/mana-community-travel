package com.manacommunity.travel.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CostBreakdownDto {
    private Long id;
    private String category;
    private BigDecimal amount;
    private String notes;
}
