package com.juanruiz.loans.Repository;


import com.juanruiz.loans.model.Loan;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LoanRepository extends ReactiveCrudRepository<Loan, UUID> {

}