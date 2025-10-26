package com.juanruiz.loans.Service;

import com.juanruiz.loans.Service.Pricing.PricingService;
import com.juanruiz.loans.dto.LoanRequest;
import com.juanruiz.loans.dto.LoanResponse;
import com.juanruiz.loans.dto.RateResponse;
import com.juanruiz.loans.model.Loan;
import com.juanruiz.loans.Repository.CustomerRepository;
import com.juanruiz.loans.Repository.LoanRepository;
import com.juanruiz.loans.dto.RateRequest;
import com.juanruiz.loans.model.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoanServiceImpl implements LoanService   {

    private final LoanRepository loanRepository;
    private final CustomerRepository customerRepository;
    private final PricingService pricingService;

    public Flux<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    public Mono<Loan> getLoanById(UUID id) {
        return loanRepository.findById(id);
    }
    public Mono<LoanResponse> createLoan(LoanRequest req) {
        RateRequest r = new RateRequest();
        r.setCurrency(req.currency());
        r.setAmount(req.amount());

        // 1) Llamada externa FUERA de la transacción
        return pricingService.getRate(r)
                .switchIfEmpty(Mono.error(new IllegalStateException("No rate found")))
                // 2) Recién aquí entras a la transacción para tocar la DB
                .flatMap(rate -> doCreateLoanTx(req, rate));
    }

    @Transactional(transactionManager = "r2dbcTransactionManager")
    Mono<LoanResponse> doCreateLoanTx(LoanRequest req, RateResponse rate) {
        return customerRepository.findByDocumentNumber(req.documentNumber())
                .switchIfEmpty(Mono.defer(() -> {
                    Customer c = new Customer();
                    c.setId(UUID.randomUUID());
                    c.setFirstName(req.firstName().trim());
                    c.setLastName(req.lastName().trim());
                    c.setDocumentNumber(req.documentNumber());
                    c.setPhoneNumber(req.phoneNumber());
                    c.setEmail(req.email());
                    c.setCreatedAt(LocalDateTime.now());
                    return customerRepository.save(c.markNew());
                }))
                .flatMap(cus -> {
                    Loan app = new Loan();
                    app.setId(UUID.randomUUID());
                    app.setCustomerId(cus.getId());
                    app.setCurrency(req.currency());
                    app.setRequestedAmount(req.amount());
                    app.setTermMonths(req.termMonths());
                    app.setRateId(rate.getRateId());
                    app.setAnnualRate(rate.getRate());
                    app.setStatus("PENDING");
                    app.setRequestedAt(LocalDateTime.now());
                    return loanRepository.save(app.markNew());
                })
                .map(app -> new LoanResponse(
                        app.getId(), app.getCustomerId(), app.getRequestedAmount(),
                        app.getCurrency(), app.getTermMonths(), app.getRateId(),
                        app.getAnnualRate(), app.getStatus()
                ));
    }
}