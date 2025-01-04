package com.ecobank.integration.fwa.cv.interoperability.payer.repository;

import com.ecobank.integration.fwa.cv.interoperability.payer.model.entities.IOSAccount;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Mono;

public interface AccountRepository extends ReactiveCrudRepository<IOSAccount, Long> {
    Mono<IOSAccount> findByAccountNo(String accountNo);

    Mono<IOSAccount> findByCustomerId(String customerId);
}
