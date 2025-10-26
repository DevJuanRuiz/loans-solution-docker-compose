package com.juanruiz.loans.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class RateResponse {
    @JsonProperty("rateId")
    private UUID rateId;
    @JsonProperty("amount")
    private BigDecimal amount;
    @JsonProperty("ratePercent")
    private BigDecimal rate;
}
