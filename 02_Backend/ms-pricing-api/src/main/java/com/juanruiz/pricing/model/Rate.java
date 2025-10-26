package com.juanruiz.pricing.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table("rate")
@Data
public class Rate {
    @Id
    @Column("rateId")
    private UUID rateId;
    @Column("currency")
    private String currency;
    @Column("minAmount")
    private Double minAmount;
    @Column("maxAmount")
    private Double maxAmount;
    @Column("ratePercent")
    private Double ratePercent;
}
