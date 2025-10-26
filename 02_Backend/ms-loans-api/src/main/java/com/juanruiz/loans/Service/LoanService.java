package com.juanruiz.loans.Service;

import com.juanruiz.loans.dto.LoanRequest;
import com.juanruiz.loans.dto.LoanResponse;
import com.juanruiz.loans.model.Loan;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface LoanService {

    Flux<Loan> getAllLoans();
    Mono<Loan> getLoanById(UUID id);
    Mono<LoanResponse> createLoan(LoanRequest req);

}
