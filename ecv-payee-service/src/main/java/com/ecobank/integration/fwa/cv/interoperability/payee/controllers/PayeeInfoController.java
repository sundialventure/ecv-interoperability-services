package com.ecobank.integration.fwa.cv.interoperability.payee.controllers;


import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCUBSAccessTokenRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.PayeeInfoResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSAccessTokenResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSErrorResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.FCUBSAuthenticationService;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;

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
    FCUBSAuthenticationService accessTokenService;


    @Value("${fcubs.webservice.customer.clientid}")
    private String username;

    @Value("${fcubs.webservice.customer.secret}")
    private String password;

    @GetMapping("/api/v1/payee/retrieve_info/{partyIdType}/{partyIdentifier}")
    public ResponseEntity<Object> RetrievePayeeInfo(@PathVariable("partyIdType") String partyIdType, @PathVariable("partyIdentifier") String partyIdentifier) {

        if (Strings.isNullOrEmpty(partyIdType) || Strings.isNullOrEmpty(partyIdentifier)) {
            return ResponseEntity.status(401).build();
        }
        Pair<FCUBSAccessTokenResponse, FCUBSErrorResponse> tokenResponse = accessTokenService.accessToken(new FCUBSAccessTokenRequest(username, password));

        String acctName = "";
        String acctId = "";
        return ResponseEntity.ok().body(new PayeeInfoResponse(acctName, acctId));
    }

}
