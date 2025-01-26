package com.ecobank.integration.fwa.cv.interoperability.payer.controllers;


import com.ecobank.integration.fwa.cv.interoperability.payer.services.TokenService;
import com.ecobank.integration.fwa.cv.interoperability.payer.helpers.CommonHelper;
import com.ecobank.integration.fwa.cv.interoperability.payer.helpers.ResponseCodes;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.dto.FieldData;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.fcubs.FCCUBSTransferRequest;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.ConfirmTransferResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.TransferResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.fcubs.FCUBSTransferResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.fcubs.common.FCUBSHeaderResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.services.payer.MJLSendMoneyService;
import com.google.common.base.Strings;
import com.google.gson.Gson;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

@RestController
@Slf4j
@RequestMapping("/api/v1/payer/transfer")
@ConditionalOnExpression("${post.controller.enabled:false}")
public class TransferController {

    @Autowired
    private MJLSendMoneyService mjlSendMoneyService;

    @Autowired
    private Environment env;




    //, headers = { "Authorization", "X-Partner-Name", "X-Affiliate-Code", "X-HMAC-Timestamp", "X-HMAC-Signature" }
    @PostMapping(value = "")
    public Mono<ResponseEntity<ConfirmTransferResponse>> Transfer(@RequestBody(required = true) FCCUBSTransferRequest request, HttpServletRequest servletRequest) throws Exception {

        log.info("lets validate the hmac");

        Optional<FieldData> toEntity;
        Optional<FieldData> fromEntity;
        Optional<FieldData> transId;

        toEntity = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "TO")).findFirst();
        fromEntity = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "FROM")).findFirst();
        transId = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "TRANSID")).findFirst();

        if (Strings.isNullOrEmpty(transId.get().getFieldValue()) || Strings.isNullOrEmpty(request.getHeaderRequest().getRequestId()) || Strings.isNullOrEmpty(request.getAccount()) || toEntity.isEmpty() || fromEntity.isEmpty() || request.getAmount().doubleValue() <= 0) {
            return Mono.just(ResponseEntity.status(401).build());
        }

        /*if ( !CommonHelper.isHmacValid(servletRequest, new Gson().toJson(request), env.getProperty("hmac.key"))) {
            log.warn("hmac error");
            String resPayload= new Gson().toJson(buildErrorResponse(request));
            //assert Objects.requireNonNull(acctRef).isPresent();
            //orderNumber.ifPresent(fieldData -> logService.saveTransLog(request.getHeaderRequest().getRequestId(), "VALIDATE", reqPayload, resPayload, "", "", ResponseCodes.VALIDATION_FAIL, fieldData.getFieldValue()));

            return Mono.just(ResponseEntity.status(401).body(buildErrorResponse(request)));
        }*/




        var res = this.mjlSendMoneyService.sendTransaction(request, transId.get().getFieldValue());
        return res.map(response -> {
            if (response.getStatus().compareToIgnoreCase("0") != 0 || response.getTransId().isEmpty()) {
                log.error("Transfer payment failed");
                return ResponseEntity.status(401).body(
                        response);
            }
            return ResponseEntity.ok().body(response);
        });
    }


    private TransferResponse buildErrorResponse(FCCUBSTransferRequest request) {
        TransferResponse fcubsTransferResponse =  new TransferResponse();
        FCUBSHeaderResponse header = new FCUBSHeaderResponse();
        fcubsTransferResponse.setAmount(BigDecimal.valueOf(0.00));
        fcubsTransferResponse.setCcy(request.getCcy());
        fcubsTransferResponse.setTransId(null);
        header.setResponseMessage("HMAC Error");
        header.setResponseCode(ResponseCodes.INVALID_TOKEN);
        header.setAffiliateCode(request.getHeaderRequest().getAffiliateCode());
        header.setRequestId(request.getHeaderRequest().getRequestId());
        fcubsTransferResponse.setHeaderResponse(header);
        return fcubsTransferResponse;
    }
}
