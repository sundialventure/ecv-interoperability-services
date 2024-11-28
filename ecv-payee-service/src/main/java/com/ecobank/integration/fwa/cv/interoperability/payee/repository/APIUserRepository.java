package com.ecobank.integration.fwa.cv.interoperability.payee.repository;

import com.ecobank.integration.fwa.cv.interoperability.payee.model.entities.APIUsers;
import java.util.Optional;
import org.springframework.data.repository.CrudRepository;

public interface APIUserRepository extends CrudRepository<APIUsers, Long> {
    Optional<APIUsers> findByUserNameIgnoreCase(String userName);

}
