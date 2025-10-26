package com.juanruiz.loans.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record LoanResponse(
        UUID loanId,
        UUID customerId,
        BigDecimal amount,
        String currency,
        int termMonths,
        UUID rateId,
        BigDecimal rate,
        String status
) {}
