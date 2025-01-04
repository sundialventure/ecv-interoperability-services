package com.ecobank.integration.fwa.cv.interoperability.payer.services.db;


import com.ecobank.integration.fwa.cv.interoperability.payer.model.entities.IOSTransactions;
import com.ecobank.integration.fwa.cv.interoperability.payer.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class PayeeDBService {

    @Autowired
    private TransactionRepository transactionRepository;

    public Flux<IOSTransactions> getPayeeTransactions(String accountNo) {
        return null;
    }

    public Mono<IOSTransactions> logTransaction(IOSTransactions newTransaction) {
        return null;
    }
}
