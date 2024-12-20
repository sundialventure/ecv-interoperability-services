/*
This is the service that channels will call for authentication
 */

package com.ecobank.integration.fwa.cv.interoperability.payee.controllers;


import com.ecobank.integration.fwa.cv.interoperability.payee.exception.RecordNotFoundException;
import com.ecobank.integration.fwa.cv.interoperability.payee.helpers.ResponseCodes;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.LoginRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.LoginResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.AuthenticateService;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.TokenService;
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
@RequestMapping("/api/v1/payer/authenticate")
@ConditionalOnExpression("${post.controller.enabled:false}")
public class AuthenticateController {

    @Autowired
    private AuthenticateService authenticateService;

    @Autowired
    private TokenService tokenService;

    @PostMapping(value = "")
    public Mono<ResponseEntity<LoginResponse>> Authenticate(@RequestBody(required = true) LoginRequest request) {
        log.info("========Start Authenticate=========");
        if (Strings.isNullOrEmpty(request.getClientId()) || Strings.isNullOrEmpty(request.getClientSecret())) {
            return Mono.just(ResponseEntity.status(401).build());
        }
        var res = this.authenticateService.isUserValid(request.getClientId(), request.getClientSecret());
        return res.map(response -> {
            if (!response.getValue0()) {
                log.error("Authentication failed");
                return ResponseEntity.status(401).body(
                        new LoginResponse(request.getClientId(), "", 0, ResponseCodes.AUTHENTICATION_FAILURE, "FAILURE"));
            }
            String token = response.getValue1().getValue0();
            tokenService.saveToken(token, 900); // Save token with 900 seconds (15 mins) TTL
            return ResponseEntity.ok().body(
                    new LoginResponse(request.getClientId(), response.getValue1().getValue0(), response.getValue1().getValue1().getTime(), ResponseCodes.SUCCESS, "SUCCESS"));
        }).onErrorResume(err ->{
            log.error(err.getMessage());
            if (err instanceof RecordNotFoundException) {
                // Handle NotFoundException-specific actions
                return Mono.just(ResponseEntity.status(404).body(
                        new LoginResponse(request.getClientId(), "", 0, ResponseCodes.CLIENT_NOT_FOUND, err.getMessage())));
            } else {
                // Handle other exceptions
                return Mono.just(ResponseEntity.status(500).body(
                        new LoginResponse(request.getClientId(), "", 0, ResponseCodes.SYSTEM_INTERNAL_ERROR, err.getMessage())));
            }

        });

    }


}
