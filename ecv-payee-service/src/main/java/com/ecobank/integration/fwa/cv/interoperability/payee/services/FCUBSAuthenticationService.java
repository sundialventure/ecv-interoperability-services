package com.ecobank.integration.fwa.cv.interoperability.payee.services;


import com.ecobank.integration.fwa.cv.interoperability.payee.clients.FCUBSClient;
import com.ecobank.integration.fwa.cv.interoperability.payee.clients.reactive.FCUBSClientReactive;
import com.ecobank.integration.fwa.cv.interoperability.payee.exception.BadRequestException;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCUBSAccessTokenRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSAccessTokenResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.javatuples.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class FCUBSAuthenticationService {


    @Autowired
    FCUBSClient client;

    @Autowired
    FCUBSClientReactive reactiveClient;

    @Autowired
    DBService logService;

    @Value("${fcubs.webservice.customer.clientid}")
    private String username;

    @Value("${fcubs.webservice.customer.secret}")
    private String password;



    public Mono<Pair<FCUBSAccessTokenResponse, FCUBSErrorResponse>> accessToken(FCUBSAccessTokenRequest request) throws ExecutionException, InterruptedException {
        log.info(request.toString());

        if (request.getClientId().isEmpty()) {
            throw new BadRequestException("Client ID is required");
        }
        if (request.getClientSecret().isEmpty()) {
            throw new BadRequestException("Client secret is required");
        }
        return reactiveClient.accessToken(request).map(result -> {
            return result;
        }).onErrorResume(Mono::error);
    }

    @Scheduled(fixedRate = 60000)
    public void keepFCUBAlive() throws ExecutionException, InterruptedException {
        var tokenObject = this.accessToken(new FCUBSAccessTokenRequest(username, password)).map(tokenResponse -> {
            if(tokenResponse.getValue0() != null){
                String newToken = tokenResponse.getValue0().getToken(); // API call to get token
                //log.info("Token Gotten {}", newToken);
                return newToken;
            }
            return "";
        }).onErrorResume(Mono::error);
        log.info("token returned {}", tokenObject.block());
    }

}
