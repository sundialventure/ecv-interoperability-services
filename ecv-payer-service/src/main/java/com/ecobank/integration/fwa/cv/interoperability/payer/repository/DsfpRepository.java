package com.ecobank.integration.fwa.cv.interoperability.payer.repository;


import com.ecobank.integration.fwa.cv.interoperability.payer.model.entities.IOSDfsp;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface DsfpRepository extends ReactiveCrudRepository<IOSDfsp, Long> {

    @Query("SELECT * FROM dfsps WHERE dfsp_name=:name LIMIT 1")
    Mono<IOSDfsp> findDsfpByName(String name);

    @Query("SELECT * FROM dfsps WHERE dfsp_id=:name LIMIT 1")
    Mono<IOSDfsp> findDsfpByFspId(String id);
}
