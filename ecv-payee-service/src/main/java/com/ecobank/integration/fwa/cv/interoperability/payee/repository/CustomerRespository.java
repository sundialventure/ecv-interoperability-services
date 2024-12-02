package com.ecobank.integration.fwa.cv.interoperability.payee.repository;

import com.ecobank.integration.fwa.cv.interoperability.payee.model.entities.IOSPayee;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.Optional;

public interface CustomerRespository extends ReactiveCrudRepository<IOSPayee, Long> {


}
