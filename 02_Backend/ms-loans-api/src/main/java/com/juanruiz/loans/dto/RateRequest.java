package com.juanruiz.loans.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RateRequest {
    private BigDecimal amount;
    private String currency;
}
