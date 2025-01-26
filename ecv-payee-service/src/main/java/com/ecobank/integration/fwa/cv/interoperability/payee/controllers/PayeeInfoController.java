package com.ecobank.integration.fwa.cv.interoperability.payee.controllers;


import com.ecobank.integration.fwa.cv.interoperability.payee.helpers.ResponseCodes;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.PayeeInfoRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.PayeeInfoResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.common.HeaderResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.DBService;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.TokenService;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.payee.PayeeInfoService;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;

import org.apache.camel.ProducerTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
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

    @Value("${affiliate.code}")
    private String affiliateCode;

    @GetMapping(value = "/api/v1/payee/retrieve_info/{partyIdType}/{partyIdentifier}", headers = {"Authorization"})
    public Mono<ResponseEntity<PayeeInfoResponse>> RetrievePayeeInfo(@PathVariable("partyIdType") String partyIdType, @PathVariable("partyIdentifier") String partyIdentifier, @RequestHeader(value = "Authorization") String jwtToken) throws Exception {

        if (Strings.isNullOrEmpty(partyIdType) || Strings.isNullOrEmpty(partyIdentifier)) {
            return Mono.just(ResponseEntity.status(401).build());
        }
        PayeeInfoRequest payeeInfoRequest = new PayeeInfoRequest();
        String token = tokenService.getToken();

        if(!token.isEmpty()){
            payeeInfoRequest.setPartyIdentifier(partyIdentifier);
            payeeInfoRequest.setPartyIdType(partyIdType);
            payeeInfoRequest.setAuthToken(token);
        }

        var res = this.payeeInfoService.getPayeeInfo(payeeInfoRequest);
        return res.map(response -> {
            if (!response.isSuccess()) {
                log.error("Retrieve Payee Info Failed");
                return ResponseEntity.status(404).body(
                        response);
            }
            return ResponseEntity.ok().body(response);
        }).onErrorResume(err ->{
            log.error(err.getMessage());
            // Handle other exceptions
            return Mono.just(ResponseEntity.status(500).body(
                    new PayeeInfoResponse(new HeaderResponse("", ResponseCodes.SYSTEM_INTERNAL_ERROR, "Internal Error. Contact Admin", affiliateCode), "", partyIdentifier, false, 500)));


        });
    }

}
