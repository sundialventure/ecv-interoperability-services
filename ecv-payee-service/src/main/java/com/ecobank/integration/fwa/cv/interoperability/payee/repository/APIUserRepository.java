package com.ecobank.integration.fwa.cv.interoperability.payee.repository;

import com.ecobank.integration.fwa.cv.interoperability.payee.model.entities.APIUsers;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface APIUserRepository extends ReactiveCrudRepository<APIUsers, Long> {

    Mono<APIUsers> findByUserName(String userName);

}
