package com.juanruiz.loans.Controller;

import com.juanruiz.loans.model.Loan;
import com.juanruiz.loans.Service.LoanService;
import com.juanruiz.loans.dto.LoanRequest;
import com.juanruiz.loans.dto.LoanResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@CrossOrigin(origins = "*",allowedHeaders = "*")
@RequestMapping("/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @GetMapping
    public Flux<Loan> getAllLoans() {
        return loanService.getAllLoans();
    }

    @GetMapping("/{id}")
    public Mono<Loan> getLoanById(@PathVariable UUID id) {
        return loanService.getLoanById(id);
    }

    @PostMapping
    public Mono<LoanResponse> createLoan(@RequestBody LoanRequest loan) {
        return loanService.createLoan(loan);
    }

}