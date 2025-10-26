package com.juanruiz.loans.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record LoanRequest(
        @NotBlank  String firstName,
        @NotBlank String lastName,
        @NotBlank @Size(max=32) String documentNumber,
        @NotBlank @Size(max=32) String phoneNumber,
        @Email @NotBlank String email,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotBlank @Size(min=3,max=3) String currency,  // "PEN"
        @Min(1) int termMonths
) {}