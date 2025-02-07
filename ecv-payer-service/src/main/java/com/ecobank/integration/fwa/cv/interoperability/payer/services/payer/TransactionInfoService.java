package com.ecobank.integration.fwa.cv.interoperability.payer.services.payer;


import com.ecobank.integration.fwa.cv.interoperability.payer.exception.BadRequestException;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.entities.IOSTransactions;
import com.ecobank.integration.fwa.cv.interoperability.payer.repository.TransactionRepository;
import com.ecobank.integration.fwa.cv.interoperability.payer.services.TokenService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.format.DateTimeFormatter;

@Service
@Slf4j
@Component("TransactionInfoService")
public class TransactionInfoService {




    @Value("${affiliate.code}")
    private String affiliateCode;

    @Autowired
    TransactionRepository transactionRepository;


    @Autowired
    private TokenService tokenService;

    public Mono<IOSTransactions> getTransactionByTransferId(String transferId) throws Exception {
        log.info(transferId);

        if (transferId.isEmpty()) {
            throw new BadRequestException("TransferId is required");
        }

        return transactionRepository.findTransactionByTransId(transferId).map( response -> {
            return response;
        }).onErrorResume(err ->{
            log.error(err.getMessage());
            return Mono.error(err);
        });
    }

    public Flux<IOSTransactions> getTransactionsByTransferDate(java.time.LocalDate transferDate) throws Exception {
        log.info(transferDate.format(DateTimeFormatter.ISO_DATE));

        return transactionRepository.findTransactionsByTransDate(transferDate).map( response -> {
            return response;
        }).onErrorResume(err ->{
            log.error(err.getMessage());
            return Mono.error(err);
        });
    }



}
