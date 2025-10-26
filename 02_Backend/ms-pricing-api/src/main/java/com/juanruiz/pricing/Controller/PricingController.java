package com.juanruiz.pricing.Controller;
import com.juanruiz.pricing.dto.RateRequest;
import com.juanruiz.pricing.dto.RateResponseDto;
import com.juanruiz.pricing.Service.PricingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/pricing")
@RequiredArgsConstructor
public class PricingController {

    private final PricingService pricingService;

    @PostMapping("/rate")
    public Mono<ResponseEntity<RateResponseDto>> getRate(@RequestBody RateRequest rateRequest){
        return pricingService.getRate(rateRequest.getCurrency(), rateRequest.getAmount())
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
