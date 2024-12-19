package com.ecobank.integration.fwa.cv.interoperability.payer.clients;


import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl.MJLAccessTokenRequest;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl.MJLSendMoneyRequest;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl.MJLSendMoneyTransferIdAcceptRequest;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl.MJLSendMoneyTransferIdRequest;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.mjl.*;
import com.ecobank.integration.fwa.cv.interoperability.payer.services.ReactiveHttpService;
import com.ecobank.integration.fwa.cv.interoperability.payer.utilities.Utilities;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.javatuples.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Component
@Slf4j
public class MojaloopClient {

    @Value("${mjl.base.url}")
    private String MJL_BASE_URL;

    @Value("${http.fcubs.timeout}")
    private long requestTimeOut;


    @Value("${http.fcubs.retry}")
    private long retryCount;

    @Value("${http.fcubs.delay}")
    private long retryDelay;

    @Autowired
    ReactiveHttpService reactiveHttpService;


    public Mono<Pair<MJLLoginResponse, MJLErrorResponse>> accessToken(MJLAccessTokenRequest payload) throws ExecutionException, InterruptedException {
        String model = new Gson().toJson(payload);
        Utilities.logHTTPRequest(model);
        MJLLoginResponse mjlLoginResponse = new MJLLoginResponse();

        return reactiveHttpService.postJson("POST", MJL_BASE_URL + "/authenticate", payload, mjlLoginResponse, "", Map.of()).map(response -> {
            var tokenResponse = (MJLLoginResponse)response;
            return new Pair<MJLLoginResponse, MJLErrorResponse>(tokenResponse, null);

        }).onErrorResume(err->{
            log.error(err.getMessage());
            return Mono.error(err);
        }).retry(retryCount).timeout(Duration.ofSeconds(requestTimeOut));
    }

    public Mono<Pair<MJLSendMoneyResponse, MJLErrorResponse>> initiateTrans(MJLSendMoneyRequest payload) throws ExecutionException, InterruptedException {
        String model = new Gson().toJson(payload);
        Utilities.logHTTPRequest(model);
        MJLSendMoneyResponse mjlSendMoneyResponse = new MJLSendMoneyResponse();

        return reactiveHttpService.postJson("POST", MJL_BASE_URL + "/secured/sendmoney", payload, mjlSendMoneyResponse, "", Map.of()).map(response -> {
            var tokenResponse = (MJLSendMoneyResponse)response;
            return new Pair<MJLSendMoneyResponse, MJLErrorResponse>(tokenResponse, null);

        }).onErrorResume(err->{
            log.error(err.getMessage());
            return Mono.error(err);
        }).retry(retryCount).timeout(Duration.ofSeconds(requestTimeOut));
    }

    public Mono<Pair<MJLSendMoneyTransferIdResponse, MJLErrorResponse>> sendTransaction(MJLSendMoneyTransferIdRequest payload, String transferId) throws ExecutionException, InterruptedException {
        String model = new Gson().toJson(payload);
        Utilities.logHTTPRequest(model);
        MJLSendMoneyTransferIdAcceptResponse mjlSendMoneyTransferIdAcceptResponse = new MJLSendMoneyTransferIdAcceptResponse();

        return reactiveHttpService.postJson("POST", MJL_BASE_URL + "/secured/sendmoney/" + transferId , payload, mjlSendMoneyTransferIdAcceptResponse, "", Map.of()).map(response -> {
            var tokenResponse = (MJLSendMoneyTransferIdResponse)response;
            return new Pair<MJLSendMoneyTransferIdResponse, MJLErrorResponse>(tokenResponse, null);

        }).onErrorResume(err->{
            log.error(err.getMessage());
            return Mono.error(err);
        }).retry(retryCount).timeout(Duration.ofSeconds(requestTimeOut));
    }


    public Mono<Pair<MJLSendMoneyTransferIdAcceptResponse, MJLErrorResponse>> confirmTransaction(MJLSendMoneyTransferIdAcceptRequest payload, String transferId) throws ExecutionException, InterruptedException {
        String model = new Gson().toJson(payload);
        Utilities.logHTTPRequest(model);
        MJLSendMoneyTransferIdAcceptResponse mjlSendMoneyTransferIdAcceptResponse = new MJLSendMoneyTransferIdAcceptResponse();

        return reactiveHttpService.postJson("POST", MJL_BASE_URL + "/secured/sendmoney/" + transferId , payload, mjlSendMoneyTransferIdAcceptResponse, "", Map.of()).map(response -> {
            var tokenResponse = (MJLSendMoneyTransferIdAcceptResponse)response;
            return new Pair<MJLSendMoneyTransferIdAcceptResponse, MJLErrorResponse>(tokenResponse, null);

        }).onErrorResume(err->{
            log.error(err.getMessage());
            return Mono.error(err);
        }).retry(retryCount).timeout(Duration.ofSeconds(requestTimeOut));
    }

}
