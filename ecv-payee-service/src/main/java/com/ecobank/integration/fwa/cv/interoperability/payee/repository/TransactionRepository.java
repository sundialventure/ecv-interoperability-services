package com.ecobank.integration.fwa.cv.interoperability.payee.repository;

import com.ecobank.integration.fwa.cv.interoperability.payee.model.entities.FCUBSTransactions;
import org.springframework.data.repository.CrudRepository;

public interface TransactionRepository extends CrudRepository<FCUBSTransactions, Long> {

}
