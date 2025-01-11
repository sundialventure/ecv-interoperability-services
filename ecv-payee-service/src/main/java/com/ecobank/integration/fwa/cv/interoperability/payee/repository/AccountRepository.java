package com.ecobank.integration.fwa.cv.interoperability.payee.repository;

import com.ecobank.integration.fwa.cv.interoperability.payee.model.entities.IOSAccount;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Mono;

public interface AccountRepository extends ReactiveCrudRepository<IOSAccount, Long> {
    Mono<IOSAccount> findByAccountNo(String accountNo);

    Mono<IOSAccount> findByCustomerId(String customerId);
}
