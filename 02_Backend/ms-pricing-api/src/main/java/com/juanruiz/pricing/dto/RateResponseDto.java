package com.juanruiz.pricing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
public class RateResponseDto {
    private UUID rateId;
    private BigDecimal amount;
    private Double ratePercent;
}
