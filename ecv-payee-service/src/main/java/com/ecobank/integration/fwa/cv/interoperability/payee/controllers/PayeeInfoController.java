package com.ecobank.integration.fwa.cv.interoperability.payee.controllers;


import com.ecobank.integration.fwa.cv.interoperability.payee.exception.RecordNotFoundException;
import com.ecobank.integration.fwa.cv.interoperability.payee.helpers.ResponseCodes;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.PayeeInfoRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCUBSAccessTokenRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.LoginResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.PayeeInfoResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSAccessTokenResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSErrorResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.common.HeaderResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.DBService;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.FCUBSAuthenticationService;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.TokenService;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.payee.PayeeInfoService;
import com.google.common.base.Strings;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;

import org.apache.camel.ProducerTemplate;
import org.javatuples.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@Slf4j
public class PayeeInfoController {

    @Autowired
    DBService dbService;

    @Autowired
    private ProducerTemplate producerTemplate;

    @Autowired
    private PayeeInfoService payeeInfoService;

    @Autowired
    private TokenService tokenService;

    @GetMapping("/api/v1/payee/retrieve_info/{partyIdType}/{partyIdentifier}")
    public Mono<ResponseEntity<PayeeInfoResponse>> RetrievePayeeInfo(@PathVariable("partyIdType") String partyIdType, @PathVariable("partyIdentifier") String partyIdentifier) throws Exception {

        if (Strings.isNullOrEmpty(partyIdType) || Strings.isNullOrEmpty(partyIdentifier)) {
            return Mono.just(ResponseEntity.status(401).build());
        }
        PayeeInfoRequest payeeInfoRequest = new PayeeInfoRequest();
        String token = tokenService.getToken();
        if(!token.isEmpty()){
            //request.setHeaderTenant(username);
            payeeInfoRequest.setPartyIdentifier(partyIdentifier);
            payeeInfoRequest.setPartyIdType(partyIdType);
            payeeInfoRequest.setAuthToken(token);
        }
        var res = this.payeeInfoService.getPayeeInfo(payeeInfoRequest);
        return res.map(response -> {
            if (!response.isSuccess()) {
                log.error("Retrieve Payee Info Failed");
                return ResponseEntity.status(401).body(
                        response);
            }

            return ResponseEntity.ok().body(response);
        }).onErrorResume(err ->{
            log.error(err.getMessage());
            if (err instanceof RecordNotFoundException) {
                // Handle NotFoundException-specific actions
                return Mono.just(ResponseEntity.status(404).body(
                        new PayeeInfoResponse(new HeaderResponse("", ResponseCodes.CLIENT_NOT_FOUND, err.getMessage()), "", partyIdentifier, false, 404)));
            } else {
                // Handle other exceptions
                return Mono.just(ResponseEntity.status(500).body(
                        new PayeeInfoResponse(new HeaderResponse("", ResponseCodes.SYSTEM_INTERNAL_ERROR, err.getMessage()), "", partyIdentifier, false, 500)));
            }

        });
    }

}
