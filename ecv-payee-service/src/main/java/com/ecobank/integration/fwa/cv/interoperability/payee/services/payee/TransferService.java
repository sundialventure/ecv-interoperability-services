package com.ecobank.integration.fwa.cv.interoperability.payee.services.payee;


import com.ecobank.integration.fwa.cv.interoperability.payee.clients.reactive.FCUBSClientReactive;
import com.ecobank.integration.fwa.cv.interoperability.payee.exception.BadRequestException;
import com.ecobank.integration.fwa.cv.interoperability.payee.helpers.ResponseCodes;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.entities.IOSTransactions;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.TransferRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCCUBSTransferRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.TransferResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSErrorResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSTransferResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.common.HeaderResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.repository.TransactionRepository;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.TokenService;
import com.ecobank.integration.fwa.cv.interoperability.payee.utilities.Utilities;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;

@Service
@Slf4j
@Component("TransferService")
public class TransferService {

    @Autowired
    FCUBSClientReactive client;

    @Autowired
    private TokenService tokenService;

    @Value("${affiliate.code}")
    private String affiliateCode;

    @Value("${affiliate.ccy}")
    private String affiliateCcy;

    @Value("${affiliate.tran.type}")
    private String transType;


    @Autowired
    TransactionRepository transactionRepository;

    public Mono<TransferResponse> receivePayment(TransferRequest request) throws Exception {
        log.info(request.toString());

        if (request.getAccountID().isEmpty()) {
            throw new BadRequestException("Account ID is required");
        }
        if (request.getTransferAmount().getAmount().isEmpty()) {
            throw new BadRequestException("Amount is required");
        }
        if (request.getTransferAmount().getCurrency().isEmpty()) {
            throw new BadRequestException("Currency is required");
        }
        if (request.getPayeeFsp().isEmpty()) {
            throw new BadRequestException("Payee Id is required");
        }

        if (request.getPayerFsp().isEmpty()) {
            throw new BadRequestException("Payer Id is required");
        }
        if (request.getNote().isEmpty()) {
            throw new BadRequestException("Transaction narration is required");
        }

        BigDecimal amount = new BigDecimal(request.getTransferAmount().getAmount());

        FCCUBSTransferRequest fccubsTransferRequest = FCCUBSTransferRequest.transformTransaction(request.getAccountID(), Utilities.genRefNumber(), affiliateCode, amount, affiliateCcy, transType);
        IOSTransactions trans = new IOSTransactions(0L, transType, request.getTransferAmount().getAmount(), request.getPayeeFsp(), request.getPayerFsp(), request.getNote(), Timestamp.valueOf(LocalDateTime.now()), request.getTransferId(), "");


        return client.transfer(fccubsTransferRequest, tokenService.getToken()).map( response -> {
            if (response.getValue0() != null){
                trans.setCorrTransId(response.getValue0().getEndToEndId());
                transactionRepository.save(trans).subscribe();
                return buildSuccessResponse(response.getValue0());
            }
            if(response.getValue1() != null){
                return buildErrorResponse(response.getValue1());
            }
            return buildErrorResponse(null);
        }).flatMap(resp->{
            //trans.setCorrTransId(resp.getTransactionId());
            transactionRepository.save(trans);
            return Mono.just(resp);
        }).onErrorResume(err ->{
            log.error(err.getMessage());
            return Mono.error(err);
        });
    }




    private TransferResponse buildSuccessResponse(FCUBSTransferResponse response) {
        if(response != null && response.getHeaderResponse().getResponseCode().compareToIgnoreCase("000") == 0){
            return new TransferResponse(new HeaderResponse(response.getHeaderResponse().getRequestId(), response.getHeaderResponse().getResponseCode(), response.getHeaderResponse().getResponseMessage()), response.getEndToEndId(),  true, 200);
        }else if(response != null && response.getHeaderResponse().getResponseCode().compareToIgnoreCase("000") != 0){
            return new TransferResponse(new HeaderResponse(response.getHeaderResponse().getRequestId(), response.getHeaderResponse().getResponseCode(), response.getHeaderResponse().getResponseMessage()), response.getEndToEndId(),  false, 500);
        }
        return new TransferResponse();
    }

    private TransferResponse buildErrorResponse(FCUBSErrorResponse response) {
        if(response != null){
            return new TransferResponse(new HeaderResponse(response.getHeaderResponse().getRequestId(), ResponseCodes.CLIENT_NOT_FOUND, "FAILURE"), "", false, response.getHttpStatus());
        }
        return new TransferResponse();
    }

    private TransferResponse buildErrorExceptionResponse(FCUBSErrorResponse response) {
        if(response != null){
            return new TransferResponse(new HeaderResponse(response.getHeaderResponse().getRequestId(), ResponseCodes.SYSTEM_INTERNAL_ERROR, "FAILURE"), "", false, response.getHttpStatus());
        }
        return new TransferResponse();
    }
}
