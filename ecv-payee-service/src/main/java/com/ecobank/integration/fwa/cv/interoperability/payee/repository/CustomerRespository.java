package com.ecobank.integration.fwa.cv.interoperability.payee.repository;

import com.ecobank.integration.fwa.cv.interoperability.payee.model.entities.FCUBSCustomers;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface CustomerRespository extends CrudRepository<FCUBSCustomers, Long> {

    Optional<FCUBSCustomers> findByPhonenum(String phoneNum);
}
