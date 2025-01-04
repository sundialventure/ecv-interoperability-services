package com.ecobank.integration.fwa.cv.interoperability.payer.repository;

import com.ecobank.integration.fwa.cv.interoperability.payer.model.entities.IOSTransMapping;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface TransactionMapRepository extends ReactiveCrudRepository<IOSTransMapping, Long> {

}
