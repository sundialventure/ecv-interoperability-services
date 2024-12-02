package com.ecobank.integration.fwa.cv.interoperability.payee.services;


import com.ecobank.integration.fwa.cv.interoperability.payee.clients.FCUBSClient;
import com.ecobank.integration.fwa.cv.interoperability.payee.exception.BadRequestException;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.TransferRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCCUBSTransferRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCUBSHeaderRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.TransferResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSCustomerEnquiryResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSErrorResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSTransferResponse;
import lombok.extern.slf4j.Slf4j;
import org.javatuples.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
@Component("TransferService")
public class TransferService {

    @Autowired
    FCUBSClient client;

    @Autowired
    private TokenService tokenService;

    @Value("${affiliate.code}")
    private String affiliateCode;

    @Value("${affiliate.ccy}")
    private String affiliateCcy;

    @Value("${affiliate.tran.type}")
    private String affiliateType;



    public TransferResponse receivePayment(TransferRequest request) throws Exception {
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

        String token = tokenService.getToken();
        FCUBSHeaderRequest headerRequest = new FCUBSHeaderRequest("", affiliateCode) ;
        String account = request.getAccountID();
        BigDecimal amount = new BigDecimal(request.getTransferAmount().getAmount());
        String ccy = affiliateCcy;
        String type = affiliateType;
        try{
            Pair<FCUBSTransferResponse, FCUBSErrorResponse> response = null;
            response = client.transfer(new FCCUBSTransferRequest(headerRequest, account, amount, ccy, type), token);
            if (response != null) {
                if (response.getValue0() != null) {
                    return buildSuccessResponse(response.getValue0());
                }
                if (response.getValue1() != null) {
                    return buildErrorResponse(response.getValue1());
                }
            }

        }catch (Exception ex){
            //ex.printStackTrace();
            log.error(ex.getMessage());
            return buildErrorExceptionResponse(new FCUBSCustomerEnquiryResponse());
        }
        return buildErrorExceptionResponse(new FCUBSCustomerEnquiryResponse());
    }


    private TransferResponse buildSuccessResponse(FCUBSTransferResponse response) {
        return new TransferResponse();
    }

    private TransferResponse buildErrorResponse(FCUBSErrorResponse response) {
        return new TransferResponse();
    }

    private TransferResponse buildErrorExceptionResponse(FCUBSCustomerEnquiryResponse response) {
        return new TransferResponse();
    }
}
