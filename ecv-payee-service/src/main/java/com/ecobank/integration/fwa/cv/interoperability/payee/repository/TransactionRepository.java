package com.ecobank.integration.fwa.cv.interoperability.payee.repository;

import com.ecobank.integration.fwa.cv.interoperability.payee.model.entities.IOSTransactions;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface TransactionRepository extends ReactiveCrudRepository<IOSTransactions, Long> {

}
