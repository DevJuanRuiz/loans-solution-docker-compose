package com.juanruiz.loans.Service.Pricing;

import com.juanruiz.loans.dto.RateResponse;
import com.juanruiz.loans.dto.RateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class PricingServiceImpl  implements PricingService {
    private final WebClient webClient;

    @Override
    public Mono<RateResponse> getRate(RateRequest request) {
        return webClient.post()
                .uri("/rate")
                .bodyValue(request)
                .exchangeToMono(res -> {
                    if (res.statusCode().value() == 404) return Mono.empty();           // no hay tasa → vacío
                    if (res.statusCode().is2xxSuccessful()) return res.bodyToMono(RateResponse.class);
                    return res.createException().flatMap(Mono::error);                  // 4xx≠404 o 5xx → error
                })
                .timeout(Duration.ofSeconds(2));

    }

}
