package com.ecobank.integration.fwa.cv.interoperability.payer.clients;


import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl.MJLAccessTokenRequest;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl.MJLSendMoneyRequest;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl.MJLSendMoneyTransferIdAcceptRequest;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl.MJLSendMoneyTransferIdRequest;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.MJLLoginResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.mjl.MJLErrorResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.mjl.MJLSendMoneyResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.mjl.MJLSendMoneyTransferIdAcceptResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.mjl.MJLSendMoneyTransferIdResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.services.ReactiveHttpService;
import com.ecobank.integration.fwa.cv.interoperability.payer.services.TokenService;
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

    @Value("${http.mjl.timeout}")
    private long requestTimeOut;


    @Value("${http.mjl.retry}")
    private long retryCount;

    @Value("${http.mjl.delay}")
    private long retryDelay;

    @Autowired
    ReactiveHttpService reactiveHttpService;

    @Autowired
    private TokenService tokenService;


    public Mono<Pair<MJLLoginResponse, MJLErrorResponse>> accessToken(MJLAccessTokenRequest payload) throws ExecutionException, InterruptedException {
        String model = new Gson().toJson(payload);
        Utilities.logHTTPRequest(model);
        MJLLoginResponse mjlLoginResponse = new MJLLoginResponse();
        MJLErrorResponse errResponse = new MJLErrorResponse();

        String token = tokenService.getToken();

        return reactiveHttpService.postJson("POST", MJL_BASE_URL + "/authenticate", payload, mjlLoginResponse, errResponse, token, Map.of()).map(response -> {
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
        MJLErrorResponse errResponse = new MJLErrorResponse();

        String token = tokenService.getToken();

        return reactiveHttpService.postJson("POST", MJL_BASE_URL + "/sendmoney", payload, mjlSendMoneyResponse, errResponse, "", Map.of()).map(response -> {
            if(response instanceof MJLSendMoneyResponse tokenResponse){
                return new Pair<MJLSendMoneyResponse, MJLErrorResponse>(tokenResponse, null);
            }else if(response instanceof MJLErrorResponse tokenResponse){
                return new Pair<MJLSendMoneyResponse, MJLErrorResponse>(null, tokenResponse);
            }
            return new Pair<MJLSendMoneyResponse, MJLErrorResponse>(null, null);

        }).onErrorResume(err->{
            log.error(err.getMessage());
            return Mono.error(err);
        }).retry(retryCount).timeout(Duration.ofSeconds(requestTimeOut));
    }

    public Mono<Pair<MJLSendMoneyTransferIdAcceptResponse, MJLErrorResponse>> sendTransaction(MJLSendMoneyTransferIdRequest payload, String transferId) throws ExecutionException, InterruptedException {
        String model = new Gson().toJson(payload);
        Utilities.logHTTPRequest(model);
        MJLSendMoneyTransferIdAcceptResponse mjlSendMoneyTransferIdAcceptResponse = new MJLSendMoneyTransferIdAcceptResponse();
        MJLErrorResponse errResponse = new MJLErrorResponse();

        //String token = tokenService.getToken();

        return reactiveHttpService.postJson("PUT", MJL_BASE_URL + "/sendmoney/" + transferId , payload, mjlSendMoneyTransferIdAcceptResponse, errResponse, "", Map.of()).map(response -> {
            if(response instanceof MJLSendMoneyTransferIdAcceptResponse tokenResponse){
                return new Pair<MJLSendMoneyTransferIdAcceptResponse, MJLErrorResponse>(tokenResponse, null);
            }else if(response instanceof MJLErrorResponse tokenResponse){
                return new Pair<MJLSendMoneyTransferIdAcceptResponse, MJLErrorResponse>(null, tokenResponse);
            }
            return new Pair<MJLSendMoneyTransferIdAcceptResponse, MJLErrorResponse>(null, null);

        }).onErrorResume(err->{
            log.error(err.getMessage());
            return Mono.error(err);
        }).retry(retryCount).timeout(Duration.ofSeconds(requestTimeOut));
    }


    public Mono<Pair<MJLSendMoneyTransferIdAcceptResponse, MJLErrorResponse>> confirmTransaction(MJLSendMoneyTransferIdAcceptRequest payload, String transferId) throws ExecutionException, InterruptedException {
        String model = new Gson().toJson(payload);
        Utilities.logHTTPRequest(model);
        MJLSendMoneyTransferIdAcceptResponse mjlSendMoneyTransferIdAcceptResponse = new MJLSendMoneyTransferIdAcceptResponse();
        MJLErrorResponse errResponse = new MJLErrorResponse();

        //String token = tokenService.getToken();

        return reactiveHttpService.postJson("PUT", MJL_BASE_URL + "/sendmoney/" + transferId , payload, mjlSendMoneyTransferIdAcceptResponse, errResponse, "", Map.of()).map(response -> {
            if(response instanceof MJLSendMoneyTransferIdAcceptResponse tokenResponse){
                return new Pair<MJLSendMoneyTransferIdAcceptResponse, MJLErrorResponse>(tokenResponse, null);
            }else if(response instanceof MJLErrorResponse tokenResponse){
                return new Pair<MJLSendMoneyTransferIdAcceptResponse, MJLErrorResponse>(null, tokenResponse);
            }
            return new Pair<MJLSendMoneyTransferIdAcceptResponse, MJLErrorResponse>(null, null);

        }).onErrorResume(err->{
            log.error(err.getMessage());
            return Mono.error(err);
        }).retry(retryCount).timeout(Duration.ofSeconds(requestTimeOut));
    }

}
