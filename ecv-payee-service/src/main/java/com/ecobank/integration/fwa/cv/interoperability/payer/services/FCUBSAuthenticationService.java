package com.ecobank.integration.fwa.cv.interoperability.payer.services;


import com.ecobank.integration.fwa.cv.interoperability.payer.clients.FCUBSClient;
import com.ecobank.integration.fwa.cv.interoperability.payer.clients.reactive.FCUBSClientReactive;
import com.ecobank.integration.fwa.cv.interoperability.payer.exception.BadRequestException;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.fcubs.FCUBSAccessTokenRequest;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.fcubs.FCUBSAccessTokenResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.fcubs.FCUBSErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.javatuples.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.concurrent.ExecutionException;

@Slf4j
@Service
public class FCUBSAuthenticationService {


    @Autowired
    FCUBSClient client;

    @Autowired
    FCUBSClientReactive reactiveClient;

    @Autowired
    DBService logService;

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

}
