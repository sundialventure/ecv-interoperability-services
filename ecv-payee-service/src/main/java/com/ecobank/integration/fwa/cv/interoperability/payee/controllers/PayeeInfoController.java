package com.ecobank.integration.fwa.cv.interoperability.payee.controllers;


import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.PayeeInfoRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCUBSAccessTokenRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.PayeeInfoResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSAccessTokenResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSErrorResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.DBService;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.FCUBSAuthenticationService;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.TokenService;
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

@RestController
@Slf4j
public class PayeeInfoController {




    @Autowired
    DBService dbService;

    @Autowired
    private ProducerTemplate producerTemplate;



    @Autowired
    private TokenService tokenService;

    @GetMapping("/api/v1/payee/retrieve_info/{partyIdType}/{partyIdentifier}")
    public ResponseEntity<Object> RetrievePayeeInfo(@PathVariable("partyIdType") String partyIdType, @PathVariable("partyIdentifier") String partyIdentifier) {

        if (Strings.isNullOrEmpty(partyIdType) || Strings.isNullOrEmpty(partyIdentifier)) {
            return ResponseEntity.status(401).build();
        }
        PayeeInfoRequest payeeInfoRequest = new PayeeInfoRequest();
        String token = tokenService.getToken();
        if(!token.isEmpty()){
            //request.setHeaderTenant(username);
            payeeInfoRequest.setPartyIdentifier(partyIdentifier);
            payeeInfoRequest.setPartyIdType(partyIdType);
            payeeInfoRequest.setAuthToken(token);
            String reqPayload= new Gson().toJson(payeeInfoRequest, PayeeInfoRequest.class);
            PayeeInfoResponse response = (PayeeInfoResponse)producerTemplate.requestBody("direct:retrieve_info", payeeInfoRequest );
            if(!response.isSuccess()){
                String resPayload= new Gson().toJson(response, PayeeInfoResponse.class);
                dbService.logRequestResponse("PAYEEINFO", reqPayload, resPayload, Integer.toString(response.getHttpStatus()));
            }

            return ResponseEntity.ok().body(response);
        }
        return ResponseEntity.notFound().build();
    }

}
