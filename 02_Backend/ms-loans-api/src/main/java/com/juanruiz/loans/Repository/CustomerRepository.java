package com.juanruiz.loans.Repository;

import com.juanruiz.loans.model.Customer;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface CustomerRepository extends ReactiveCrudRepository<Customer, UUID> {
    Mono<Customer> findByDocumentNumber(String documentNumber);
}
