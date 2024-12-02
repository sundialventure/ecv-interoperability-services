package com.ecobank.integration.fwa.cv.interoperability.payee.clients;


import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.PayeeInfoRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCCUBSTransferRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCUBSAccessTokenRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCUBSCustomerEnquiryRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSAccessTokenResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSCustomerEnquiryResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSErrorResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSTransferResponse;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.javatuples.Pair;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Component
@Slf4j
public class FCUBSClient {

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

    public Pair<FCUBSAccessTokenResponse, FCUBSErrorResponse> accessToken(FCUBSAccessTokenRequest payload) throws ExecutionException, InterruptedException {
        String model = new Gson().toJson(payload);
        logHTTPRequest(model);


        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create(FCUBS_WEBSERVICE_AUTHENTICATE_ENDPOINT))
                .header("Content-Type", "application/json")
                //.header("Authorization", "Basic " + basicAuthKey.trim())
                .POST(HttpRequest.BodyPublishers.ofString(model))
                .timeout(Duration.ofMillis(requestTimeOut))
                .build();

        HttpResponse<String> response = client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).get();
        logHTTPResponse(response);

        if(response.statusCode() == 200){
            return new Pair<FCUBSAccessTokenResponse, FCUBSErrorResponse>(new Gson().fromJson(response.body(), FCUBSAccessTokenResponse.class), null);
        }else{
            return new Pair<FCUBSAccessTokenResponse, FCUBSErrorResponse>(null, new Gson().fromJson(response.body(), FCUBSErrorResponse.class));
        }

    }

    public Pair<FCUBSCustomerEnquiryResponse, FCUBSErrorResponse> customerEnquiry(FCUBSCustomerEnquiryRequest payload, String authToken) throws ExecutionException, InterruptedException, URISyntaxException {

        String model = new Gson().toJson(payload);
        logHTTPRequest(model);

        int sendCt =0;
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(FCUBS_WEBSERVICE_CUSTOMER_ENDPOINT))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + authToken.trim().replaceAll("(\\r|\\n)", ""))

                .POST(HttpRequest.BodyPublishers.ofString(model))
                .timeout(Duration.ofMillis(requestTimeOut))
                .build();
        HttpResponse<String> response = client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).get();
        logHTTPResponse(response);


        if(response.statusCode() == 200){
            FCUBSCustomerEnquiryResponse responsePayload = new Gson().fromJson(response.body(), FCUBSCustomerEnquiryResponse.class);

            if(responsePayload != null){

                return new Pair<FCUBSCustomerEnquiryResponse, FCUBSErrorResponse>(responsePayload, null);
            }
        }
        else if (response.statusCode() != 422){
            while (sendCt < retryCount) {
                sendCt++;
                Thread.sleep(retryDelay);
                response = client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).get();
                if(response.statusCode() == 200){
                    break;
                }
            }
        }
        return new Pair<>(null, new Gson().fromJson(response.body(), FCUBSErrorResponse.class));
    }

    public Pair<FCUBSTransferResponse, FCUBSErrorResponse> transfer(FCCUBSTransferRequest payload, String authToken) throws ExecutionException, InterruptedException, URISyntaxException {
        String model = new Gson().toJson(payload);
        logHTTPRequest(model);

        int sendCt =0;
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(FCUBS_WEBSERVICE_CUSTOMER_ENDPOINT))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + authToken.trim().replaceAll("(\\r|\\n)", ""))

                .POST(HttpRequest.BodyPublishers.ofString(model))
                .timeout(Duration.ofMillis(requestTimeOut))
                .build();
        HttpResponse<String> response = client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).get();
        logHTTPResponse(response);

        if(response.statusCode() == 200){
            FCUBSTransferResponse responsePayload = new Gson().fromJson(response.body(), FCUBSTransferResponse.class);

            if(responsePayload != null){
                return new Pair<>(responsePayload, null);
            }
        }
        else if (response.statusCode() != 422){
            while (sendCt < retryCount) {
                sendCt++;
                Thread.sleep(retryDelay);
                response = client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).get();
                if(response.statusCode() == 200){
                    break;
                }
            }
        }
        return new Pair<>(null, new Gson().fromJson(response.body(), FCUBSErrorResponse.class));
    }

    private void logHTTPResponse(HttpResponse<String> response) {
        log.info("API response {}", response.body());
        log.info("API status code {}", response.statusCode());
        log.info("API headers {}", response.headers().toString());
    }

    private void logHTTPRequest(String model) {
        log.info("API Request {}", model);
    }

}
