package com.ecobank.integration.fwa.cv.interoperability.payee.controllers;


import com.ecobank.integration.fwa.cv.interoperability.payee.exception.RecordNotFoundException;
import com.ecobank.integration.fwa.cv.interoperability.payee.helpers.ResponseCodes;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.PayeeInfoRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.TransAmount;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.TransferRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.PayeeInfoResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.TransferResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.common.HeaderResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.TokenService;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.payee.PayeeInfoService;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.payee.TransferService;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@Slf4j
@RequestMapping("/api/v1/payee/transfer")
@ConditionalOnExpression("${post.controller.enabled:false}")
public class TransferController {

    @Autowired
    private TransferService transferService;

    @Autowired
    private TokenService tokenService;

    @PostMapping(value = "")
    public Mono<ResponseEntity<TransferResponse>> Transfer(@RequestBody(required = true) TransferRequest request) throws Exception {

        if (Strings.isNullOrEmpty(request.getTransferId()) || Strings.isNullOrEmpty(request.getAccountID()) || Strings.isNullOrEmpty(request.getPayeeFsp()) || Strings.isNullOrEmpty(request.getPayerFsp() ) || Double.parseDouble(request.getTransferAmount().getAmount()) <= 0) {
            return Mono.just(ResponseEntity.status(401).build());
        }
        String token = tokenService.getToken();

        var res = this.transferService.receivePayment(request);
        return res.map(response -> {
            if (!response.isSuccess()) {
                log.error("Transfer payment failed");
                return ResponseEntity.status(401).body(
                        response);
            }
            return ResponseEntity.ok().body(response);
        }).onErrorResume(err ->{
            log.error(err.getMessage());
            if (err instanceof RecordNotFoundException) {
                // Handle NotFoundException-specific actions
                return Mono.just(ResponseEntity.status(404).body(
                        new TransferResponse(new HeaderResponse("", ResponseCodes.CLIENT_NOT_FOUND, err.getMessage()),  "", false, 404)));
            } else {
                // Handle other exceptions
                return Mono.just(ResponseEntity.status(500).body(
                        new TransferResponse(new HeaderResponse("", ResponseCodes.SYSTEM_INTERNAL_ERROR, err.getMessage()), "", false, 500)));
            }

        });
    }
}
