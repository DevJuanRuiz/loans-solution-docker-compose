package com.juanruiz.loans.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.data.relational.core.mapping.Column;

import jakarta.validation.constraints.*;

@Table("loans")
@Data
public final class Loan implements Persistable<UUID> {
    @Id
    @Column("id")
    private UUID id;
    @NotNull
    @Column("customer_id")
    private UUID customerId;
    @NotBlank
    @Size(min=3, max=3)
    private String currency;

    @NotNull @DecimalMin("0.01") @Column("requested_amount")
    private BigDecimal requestedAmount;
    @Min(1) @Column("term_months")
    private int termMonths = 12;

    @Column("rate_id")
    private UUID rateId;

    @Column("annual_rate")
    private BigDecimal AnnualRate;

    @NotBlank @Size(max=20)
    private String status = "PENDING";

    @Column("requested_at") private LocalDateTime requestedAt;
    @Column("created_at")   private LocalDateTime createdAt;
    @Column("updated_at")   private LocalDateTime updatedAt;

    @Transient
    private boolean isNew;
    @Override
    public boolean isNew() { return isNew || id == null; }
    public Loan markNew() { this.isNew = true; return this; }
}

