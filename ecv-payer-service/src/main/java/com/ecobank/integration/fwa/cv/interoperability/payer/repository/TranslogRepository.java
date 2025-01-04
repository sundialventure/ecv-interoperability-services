package com.ecobank.integration.fwa.cv.interoperability.payer.repository;

import com.ecobank.integration.fwa.cv.interoperability.payer.model.entities.IOSTransactions;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.entities.IOSTranslog;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface TranslogRepository extends ReactiveCrudRepository<IOSTranslog, Long> {
}
