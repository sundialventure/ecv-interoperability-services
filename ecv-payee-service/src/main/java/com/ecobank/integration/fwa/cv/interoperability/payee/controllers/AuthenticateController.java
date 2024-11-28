package com.ecobank.integration.fwa.cv.interoperability.payee.controllers;


import com.ecobank.integration.fwa.cv.interoperability.payee.helpers.ResponseCodes;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.LoginRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.LoginResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.AuthenticateService;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/api/v1/payee/authenticate")
@ConditionalOnExpression("${post.controller.enabled:false}")
public class AuthenticateController {

    @Autowired
    private AuthenticateService authenticateService;

    @PostMapping(value = "")
    public ResponseEntity<LoginResponse> Authenticate(@RequestBody(required = true) LoginRequest request) {
        log.info("========Start Authenticate=========");
        if (Strings.isNullOrEmpty(request.getClientId()) || Strings.isNullOrEmpty(request.getClientSecret())) {
            return ResponseEntity.status(401).build();
        }

        var res = this.authenticateService.isUserValid(request.getClientId(), request.getClientSecret());
        log.info("done with the validation....");
        if(!res.getValue0()){
            log.error("Authentication failed");
            return ResponseEntity.status(401).body(
                    new LoginResponse(request.getClientId(), "", 0, ResponseCodes.VALIDATION_FAIL, "FAILURE"));
        }

        return ResponseEntity.ok().body(
                new LoginResponse(request.getClientId(), res.getValue1().getValue0(), res.getValue1().getValue1().getTime(), ResponseCodes.SUCCESS, "SUCCESS"));
    }


}
