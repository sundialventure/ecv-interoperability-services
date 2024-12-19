package com.ecobank.integration.fwa.cv.interoperability.payer.repository;

import com.ecobank.integration.fwa.cv.interoperability.payer.model.entities.IOSPayee;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface CustomerRespository extends ReactiveCrudRepository<IOSPayee, Long> {


}
