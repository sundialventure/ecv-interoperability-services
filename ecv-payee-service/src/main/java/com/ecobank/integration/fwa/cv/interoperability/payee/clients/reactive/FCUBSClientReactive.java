package com.ecobank.integration.fwa.cv.interoperability.payee.clients.reactive;

import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCCUBSTransferRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCUBSAccessTokenRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCUBSCustomerEnquiryRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSAccessTokenResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSCustomerEnquiryResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSErrorResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSTransferResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.common.HeaderResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.ReactiveHttpService;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.async.methods.SimpleHttpResponse;
import org.javatuples.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.net.URISyntaxException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Component
@Slf4j
public class FCUBSClientReactive {
    @Value("${fcubs.webservice.customer.endpoint}")
    private String FCUBS_WEBSERVICE_CUSTOMER_ENDPOINT;

    @Value("${fcubs.webservice.transaction.endpoint}")
    private String FCUBS_WEBSERVICE_TRANSACTION_ENDPOINT;

    @Value("${fcubs.webservice.customer.clientid}")
    private String FCUBS_WEBSERVICE_CUSTOMER_CLIENTID;


    @Value("${fcubs.webservice.customer.secret}")
    private String FCUBS_WEBSERVICE_CUSTOMER_SECRET;

    @Value("${fcubs.webservice.authenticate.endpoint}")
    private String FCUBS_WEBSERVICE_AUTHENTICATE_ENDPOINT;



    @Value("${http.fcubs.timeout}")
    private long requestTimeOut;


    @Value("${http.fcubs.retry}")
    private long retryCount;

    @Value("${http.fcubs.delay}")
    private long retryDelay;

    @Autowired
    ReactiveHttpService reactiveHttpService;

    public Mono<Pair<FCUBSAccessTokenResponse, FCUBSErrorResponse>> accessToken(FCUBSAccessTokenRequest payload) throws ExecutionException, InterruptedException {
        String model = new Gson().toJson(payload);
        logHTTPRequest(model);
        FCUBSAccessTokenResponse fcubsAccessTokenResponse = new FCUBSAccessTokenResponse();

        return reactiveHttpService.postJson(FCUBS_WEBSERVICE_AUTHENTICATE_ENDPOINT, payload, fcubsAccessTokenResponse, "", Map.of()).map(response -> {
            var tokenResponse = (FCUBSAccessTokenResponse)response;
            return new Pair<FCUBSAccessTokenResponse, FCUBSErrorResponse>(tokenResponse, null);

        }).onErrorResume(err->{
            log.error(err.getMessage());
            return Mono.error(err);
        }).retry(retryCount).timeout(Duration.ofSeconds(requestTimeOut));
    }

    public Mono<Pair<FCUBSCustomerEnquiryResponse, FCUBSErrorResponse>> customerEnquiry(FCUBSCustomerEnquiryRequest payload, String authToken) throws ExecutionException, InterruptedException, URISyntaxException {

        String model = new Gson().toJson(payload);
        logHTTPRequest(model);
        FCUBSCustomerEnquiryResponse fcubsCustomerEnquiryResponse = new FCUBSCustomerEnquiryResponse();
        return reactiveHttpService.postJson(FCUBS_WEBSERVICE_CUSTOMER_ENDPOINT, payload, fcubsCustomerEnquiryResponse, authToken, Map.of()).map(response -> {
            var enquiryResponse = (FCUBSCustomerEnquiryResponse)response;

            return new Pair<FCUBSCustomerEnquiryResponse, FCUBSErrorResponse>(enquiryResponse, null);

        }).onErrorResume(err->{
            log.error(err.getMessage());
            return Mono.error(err);
        }).retryWhen(
                Retry.fixedDelay(retryCount, Duration.ofSeconds(retryDelay))
        ).timeout(Duration.ofSeconds(requestTimeOut));

    }


    public Mono<Pair<FCUBSTransferResponse, FCUBSErrorResponse>> transfer(FCCUBSTransferRequest payload, String authToken) throws ExecutionException, InterruptedException, URISyntaxException {
        String model = new Gson().toJson(payload);
        logHTTPRequest(model);
        FCCUBSTransferRequest fccubsTransferRequest = new FCCUBSTransferRequest();
        return reactiveHttpService.postJson(FCUBS_WEBSERVICE_TRANSACTION_ENDPOINT, payload, fccubsTransferRequest, authToken, Map.of()).map(response -> {
            var transferResponse = (FCUBSTransferResponse)response;
            return new Pair<FCUBSTransferResponse, FCUBSErrorResponse>(transferResponse, null);
            /*}else{
                return new Pair<FCUBSTransferResponse, FCUBSErrorResponse>(null, new Gson().fromJson(httpResponse.getBodyText(), FCUBSErrorResponse.class));
            }*/
        }).onErrorResume(err->{
            log.error(err.getMessage());
            return Mono.error(err);
        }).retryWhen(
                Retry.fixedDelay(retryCount, Duration.ofSeconds(retryDelay))
        ).timeout(Duration.ofSeconds(requestTimeOut));
    }




    private void logHTTPResponse(SimpleHttpResponse response, String URL) {
        log.info("URL {}", URL);
        log.info("API response {}", response.getBodyText());
        log.info("API status code {}", response.getCode());
        log.info("API headers {}", (Object) response.getHeaders());
    }

    private void logHTTPRequest(String model) {
        log.info("API Request {}", model);
    }

}
