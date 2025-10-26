package com.juanruiz.pricing.Service;
import com.juanruiz.pricing.dto.RateResponseDto;
import com.juanruiz.pricing.Repository.PricingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PricingService implements IPricingService {

    private final PricingRepository _pricingRepository;
    @Override
    public Mono<RateResponseDto> getRate(String currency, BigDecimal amount) {
        return _pricingRepository.findApplicable(currency,amount)
                .map(rule -> new RateResponseDto(rule.getRateId(),amount, rule.getRatePercent()));
    }
}
