package com.ecobank.integration.fwa.cv.interoperability.payee.services.payee;


import com.ecobank.integration.fwa.cv.interoperability.payee.clients.FCUBSClient;
import com.ecobank.integration.fwa.cv.interoperability.payee.clients.reactive.FCUBSClientReactive;
import com.ecobank.integration.fwa.cv.interoperability.payee.exception.BadRequestException;
import com.ecobank.integration.fwa.cv.interoperability.payee.helpers.ResponseCodes;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.TransferRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCCUBSTransferRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCUBSHeaderRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.PayeeInfoResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.TransferResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSCustomerEnquiryResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSErrorResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSTransferResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.common.HeaderResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.TokenService;
import com.ecobank.integration.fwa.cv.interoperability.payee.utilities.Utilities;
import lombok.extern.slf4j.Slf4j;
import org.javatuples.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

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

        BigDecimal amount = new BigDecimal(request.getTransferAmount().getAmount());

        FCCUBSTransferRequest fccubsTransferRequest = FCCUBSTransferRequest.transformTransaction(request.getAccountID(), Utilities.genRefNumber(), affiliateCode, amount, affiliateCcy, transType);

        return client.transfer(fccubsTransferRequest, tokenService.getToken()).map( response -> {
            if (response.getValue0() != null){
                return buildSuccessResponse(response.getValue0());
            }
            if(response.getValue1() != null){
                return buildErrorResponse(response.getValue1());
            }
            return buildErrorResponse(null);
        }).onErrorResume(err ->{
            log.error(err.getMessage());
            return Mono.error(err);
        });
    }




    private TransferResponse buildSuccessResponse(FCUBSTransferResponse response) {
        if(response != null){
            return new TransferResponse(new HeaderResponse(response.getHeaderResponse().getRequestId(), ResponseCodes.SUCCESS, "SUCCESS"), response.getEndToEndId(),  true, 200);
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
