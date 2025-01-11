package com.ecobank.integration.fwa.cv.interoperability.payee.repository;

import com.ecobank.integration.fwa.cv.interoperability.payee.model.entities.IOSTransMapping;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface TransactionMapRepository extends ReactiveCrudRepository<IOSTransMapping, Long> {

}
