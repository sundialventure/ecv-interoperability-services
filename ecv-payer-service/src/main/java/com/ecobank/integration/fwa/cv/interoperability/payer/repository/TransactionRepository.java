package com.ecobank.integration.fwa.cv.interoperability.payer.repository;

import com.ecobank.integration.fwa.cv.interoperability.payer.model.entities.IOSTransactions;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface TransactionRepository extends ReactiveCrudRepository<IOSTransactions, Long> {

    @Query("SELECT * FROM transactions WHERE trans_id=:trans_id AND mjl_current_state=:status LIMIT 1")
    Mono<IOSTransactions> findTransactionByTransIdAndStatus(String transId, String status);
}
