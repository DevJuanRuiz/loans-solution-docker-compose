package com.juanruiz.pricing.Repository;
import com.juanruiz.pricing.model.Rate;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.UUID;


public interface PricingRepository extends ReactiveCrudRepository<Rate, UUID> {
    @Query("""
    SELECT TOP (1) rateId, currency, minAmount, maxAmount, ratePercent
    FROM rate
    WHERE currency = :currency
      AND minAmount <= :amount
      AND (maxAmount IS NULL OR maxAmount >= :amount)
    ORDER BY minAmount DESC
  """)
    Mono<Rate> findApplicable(String currency, BigDecimal amount);
}
