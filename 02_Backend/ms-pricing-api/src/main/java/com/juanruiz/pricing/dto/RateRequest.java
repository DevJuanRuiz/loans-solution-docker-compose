package com.juanruiz.pricing.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Data
public class RateRequest {
    private BigDecimal amount;
    private String currency;
}