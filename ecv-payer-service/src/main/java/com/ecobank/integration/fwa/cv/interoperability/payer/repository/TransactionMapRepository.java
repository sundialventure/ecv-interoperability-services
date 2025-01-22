package com.ecobank.integration.fwa.cv.interoperability.payer.repository;

import com.ecobank.integration.fwa.cv.interoperability.payer.model.entities.IOSTransMapping;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface TransactionMapRepository extends ReactiveCrudRepository<IOSTransMapping, Long> {
    @Query("SELECT * FROM trans_mapping WHERE trans_id=:trans_id  LIMIT 1")
    Mono<IOSTransMapping> findTransactionMapping(String transId);
}
