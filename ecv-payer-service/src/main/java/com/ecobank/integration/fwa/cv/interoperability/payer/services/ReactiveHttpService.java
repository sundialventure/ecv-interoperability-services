package com.ecobank.integration.fwa.cv.interoperability.payer.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.impl.async.CloseableHttpAsyncClient;
import org.apache.hc.client5.http.async.methods.SimpleHttpRequest;
import org.apache.hc.client5.http.async.methods.SimpleHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Map;



@Slf4j
@Service
public class ReactiveHttpService {

    @Autowired
    private CloseableHttpAsyncClient httpAsyncClient;



    private final ObjectMapper objectMapper = new ObjectMapper();

    public Mono<Object> postJson(String method, String url, Object requestObject, Object responseObject, Object errObject, String token, Map<String, Object> headers) {
        try {
            String jsonBody = objectMapper.writeValueAsString(requestObject);

            SimpleHttpRequest request = SimpleHttpRequest.create(method, url);

            if(!token.isEmpty() ){
                request.addHeader("Authorization", "Bearer " + token.trim().replaceAll("(\\r|\\n)", ""));
            }
            request.addHeader("Content-Type", "application/json");

            headers.keySet().forEach(key -> {
                request.addHeader(key, headers.get(key));
            });
            log.info("Request: {}", jsonBody);
            request.setBody(jsonBody, ContentType.APPLICATION_JSON);

            return executeReactiveRequest(request)
                    .flatMap(response -> mapResponseBody(response, url, responseObject.getClass(), errObject.getClass()));
        } catch (Exception e) {
            return Mono.error(e);
        }
    }

    private Mono<SimpleHttpResponse> executeReactiveRequest(SimpleHttpRequest request) {
        return Mono.create(sink -> httpAsyncClient.execute(request, new org.apache.hc.core5.concurrent.FutureCallback<>() {
            @Override
            public void completed(SimpleHttpResponse result) {
                var bodyres = result.getBodyText();
                log.info("Response: {}", bodyres);
                sink.success(result);
            }

            @Override
            public void failed(Exception ex) {
                sink.error(ex);
            }

            @Override
            public void cancelled() {
                sink.error(new RuntimeException("Request was cancelled"));
            }
        }));
    }

    private <T, S> Mono<T> mapResponseBody(SimpleHttpResponse response, String url, Class<T> clazz, Class<S> errClazz) {
        logHTTPResponse(response, url);
        if(response.getCode() == 200){
            return Mono.fromCallable(() -> objectMapper.readValue(response.getBodyText(), clazz)).onErrorResume(Mono::error);
        }
        if(response.getCode() == 500){
            return (Mono<T>) Mono.fromCallable(() -> objectMapper.readValue(response.getBodyText(), errClazz)).onErrorResume(Mono::error);
        }
        return (Mono<T>) Mono.fromCallable(() -> objectMapper.readValue(response.getBodyText(), errClazz)).onErrorResume(Mono::error);
    }

    private void logHTTPResponse(SimpleHttpResponse response, String URL) {
        log.info("URL {}", URL);
        log.info("API response {}", response.getBodyText());
        log.info("API status code {}", response.getCode());
        log.info("API headers {}", (Object) response.getHeaders());
    }
}