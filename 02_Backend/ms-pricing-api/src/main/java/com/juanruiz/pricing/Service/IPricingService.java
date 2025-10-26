package com.juanruiz.pricing.Service;

import com.juanruiz.pricing.dto.RateResponseDto;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public interface IPricingService {
    Mono<RateResponseDto> getRate(String currency, BigDecimal amount);
}
