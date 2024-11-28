package com.ecobank.integration.fwa.cv.interoperability.payee.repository;

import com.ecobank.integration.fwa.cv.interoperability.payee.model.entities.FCUBSAccount;
import org.springframework.data.repository.CrudRepository;

public interface AccountRepository extends CrudRepository<FCUBSAccount, Long> {
}
