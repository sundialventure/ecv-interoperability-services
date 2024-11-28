package com.ecobank.integration.fwa.cv.interoperability.payee.controllers;


import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.TransferRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.TransferResponse;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/api/v1/payee/transfer")
@ConditionalOnExpression("${post.controller.enabled:false}")
public class TransferController {

    @PostMapping(value = "")
    public ResponseEntity<TransferResponse> Transfer(@RequestBody(required = true) TransferRequest request) {

        if (Strings.isNullOrEmpty(request.getTransferId()) || Strings.isNullOrEmpty(request.getAccountID()) || Strings.isNullOrEmpty(request.getPayeeFsp()) || Strings.isNullOrEmpty(request.getPayerFsp())) {
            return ResponseEntity.status(401).build();
        }

        return ResponseEntity.ok(new TransferResponse("1091019110"));
    }
}
