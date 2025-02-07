package com.ecobank.integration.fwa.cv.interoperability.payee.services.payee;


import com.ecobank.integration.fwa.cv.interoperability.payee.clients.reactive.FCUBSClientReactive;
import com.ecobank.integration.fwa.cv.interoperability.payee.helpers.ResponseCodes;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.common.HeaderResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.TokenService;
import com.ecobank.integration.fwa.cv.interoperability.payee.utilities.Utilities;
import com.ecobank.integration.fwa.cv.interoperability.payee.exception.BadRequestException;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.PayeeInfoRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCUBSCustomerEnquiryRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.PayeeInfoResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSCustomerEnquiryResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Service
@Slf4j
@Component("PayeeInfoService")
public class PayeeInfoService {


    @Autowired
    FCUBSClientReactive client;

    @Autowired
    FCUBSCustomerEnquiryRequest fcubsCustomerEnquiryRequest;

    @Value("${affiliate.code}")
    private String affiliateCode;


    @Autowired
    private TokenService tokenService;

    public Mono<PayeeInfoResponse> getPayeeInfo(PayeeInfoRequest request) throws Exception {
        log.info(request.toString());

        if (request.getPartyIdentifier().isEmpty()) {
            throw new BadRequestException("Party Identifier is required");
        }
        if (request.getPartyIdType().isEmpty()) {
            throw new BadRequestException("Party Id Type is required");
        }


        String token = tokenService.getToken();

        return client.customerEnquiry(fcubsCustomerEnquiryRequest.transformCustomerEnquiry(request.getPartyIdentifier(), Utilities.genRefNumber(), affiliateCode), token).map( response -> {
            if (response.getValue0() != null){
                return buildSuccessResponse(response.getValue0(), request);
            }
            if(response.getValue1() != null){
                return buildErrorResponse(response.getValue1(), request);
            }
            return buildErrorResponse(null, request);
        }).onErrorResume(err ->{
            log.error(err.getMessage());
            return Mono.error(err);
        });

    }

    private PayeeInfoResponse buildSuccessResponse(FCUBSCustomerEnquiryResponse response, PayeeInfoRequest request) {
        if(response != null){
            if(Objects.equals(response.getHeaderResponse().getResponseCode(), "000") && Objects.equals(response.getStatus(), "ACTIVE")){
                return new PayeeInfoResponse(new HeaderResponse(response.getHeaderResponse().getRequestId(), ResponseCodes.SUCCESS, "SUCCESS", affiliateCode), response.getCustomerName(), response.getAccountId(), true, 200);
            }else{
                return new PayeeInfoResponse(new HeaderResponse(response.getHeaderResponse().getRequestId(), response.getHeaderResponse().getResponseCode(), response.getHeaderResponse().getResponseMessage(), affiliateCode), response.getCustomerName(), request.getPartyIdentifier(), false, Integer.parseInt(response.getHeaderResponse().getResponseCode()));
            }
        }
        return new PayeeInfoResponse();
    }

    private PayeeInfoResponse buildErrorResponse(FCUBSErrorResponse response, PayeeInfoRequest request) {
        if(response != null){
            return new PayeeInfoResponse(new HeaderResponse(response.getHeaderResponse().getRequestId(), ResponseCodes.CLIENT_NOT_FOUND, "FAILURE", affiliateCode), "", null, true, response.getHttpStatus());
        }
        return new PayeeInfoResponse();
    }

    private PayeeInfoResponse buildErrorExceptionResponse(FCUBSErrorResponse response) {
        if(response != null){
            return new PayeeInfoResponse(new HeaderResponse(response.getHeaderResponse().getRequestId(), ResponseCodes.SYSTEM_INTERNAL_ERROR, "FAILURE", affiliateCode), "", "", true, response.getHttpStatus());
        }
        return new PayeeInfoResponse();
    }


    //@Scheduled(fixedRate = 60000)
    public void keepFCUBAlive() throws Exception {
        var tokenObject = this.getPayeeInfo(new PayeeInfoRequest("MSDIDN", "2385237425", tokenService.getToken())).map(tokenResponse -> {
            if(tokenResponse.getHeaderResponse().getResponseCode().compareToIgnoreCase("000") == 0){
                // API call to get token
                //log.info("Token Gotten {}", newToken);
                return tokenResponse.getAccountId();
            }
            return "";
        }).onErrorResume(Mono::error);
        log.info("account returned {}", tokenObject.block());
    }
}
