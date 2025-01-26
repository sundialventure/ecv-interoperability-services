package com.ecobank.integration.fwa.cv.interoperability.payer.controllers;


import com.ecobank.integration.fwa.cv.interoperability.payer.services.TokenService;
import com.ecobank.integration.fwa.cv.interoperability.payer.helpers.CommonHelper;
import com.ecobank.integration.fwa.cv.interoperability.payer.helpers.ResponseCodes;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.dto.FieldData;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.fcubs.FCCUBSTransferRequest;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.ConfirmTransferResponse;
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
@RequestMapping("/api/v1/payer/transfer/confirm")
@ConditionalOnExpression("${post.controller.enabled:false}")
public class ConfirmTransferController {

    @Autowired
    private MJLSendMoneyService mjlSendMoneyService;

    @Autowired
    private Environment env;



    //headers = { "Authorization", "X-Partner-Name", "X-Affiliate-Code", "X-HMAC-Timestamp", "X-HMAC-Signature" }
    @PostMapping(value = "")
    public Mono<ResponseEntity<ConfirmTransferResponse>> ConfirmTransfer(@RequestBody(required = true) FCCUBSTransferRequest request, HttpServletRequest servletRequest) throws Exception {

        log.info("lets validate the hmac");

        Optional<FieldData> transId;
        Optional<FieldData> acceptQuote;

        transId = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "TRANSID")).findFirst();
        acceptQuote = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "ACCEPTQUOTE")).findFirst();

        if (Strings.isNullOrEmpty(transId.get().getFieldValue()) || Strings.isNullOrEmpty(acceptQuote.get().getFieldValue()) || Strings.isNullOrEmpty(request.getAccount()) ) {
            return Mono.just(ResponseEntity.status(401).build());
        }

        /*if ( !CommonHelper.isHmacValid(servletRequest, new Gson().toJson(request), env.getProperty("hmac.key"))) {
            log.warn("hmac error");
            String resPayload= new Gson().toJson(buildErrorResponse(request));
            //assert Objects.requireNonNull(acctRef).isPresent();
            //orderNumber.ifPresent(fieldData -> logService.saveTransLog(request.getHeaderRequest().getRequestId(), "VALIDATE", reqPayload, resPayload, "", "", ResponseCodes.VALIDATION_FAIL, fieldData.getFieldValue()));

            return Mono.just(ResponseEntity.status(401).body(buildErrorResponse(request)));
        }*/



        var res = this.mjlSendMoneyService.confirmTransaction(request, transId.get().getFieldValue(), Boolean.parseBoolean(acceptQuote.get().getFieldValue()));
        return res.map(response -> {
            if(response != null) {
                if (((ConfirmTransferResponse) response).getStatus().compareToIgnoreCase("0") != 0 || ((ConfirmTransferResponse) response).getTransId().isEmpty()) {
                    log.error("Transfer payment failed");
                    return ResponseEntity.status(401).body(
                            (ConfirmTransferResponse) response);
                }
                return ResponseEntity.ok().body((ConfirmTransferResponse) response);
            }
            //log.info((String) response);
            return ResponseEntity.status(500).body(
                    buildErrorResponse(request));
        });
    }


    private ConfirmTransferResponse buildErrorResponse(FCCUBSTransferRequest request) {
        ConfirmTransferResponse fcubsTransferResponse =  new ConfirmTransferResponse();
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
