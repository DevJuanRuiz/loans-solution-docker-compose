package com.juanruiz.loans.Service.Pricing;
import com.juanruiz.loans.dto.RateResponse;
import com.juanruiz.loans.dto.RateRequest;
import reactor.core.publisher.Mono;

public interface PricingService {
    Mono<RateResponse> getRate(RateRequest request);
}
