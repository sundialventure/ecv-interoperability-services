package com.ecobank.integration.fwa.cv.interoperability.payee.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.impl.async.CloseableHttpAsyncClient;
import org.apache.hc.client5.http.async.methods.SimpleHttpRequest;
import org.apache.hc.client5.http.async.methods.SimpleHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static io.netty.handler.codec.http.HttpHeaders.addHeader;

@Service
public class ReactiveHttpService {

    @Autowired
    private CloseableHttpAsyncClient httpAsyncClient;



    private final ObjectMapper objectMapper = new ObjectMapper();

    public Mono<Object> postJson(String url, Object requestObject, String token, Map<String, Object> headers) {
        try {
            String jsonBody = objectMapper.writeValueAsString(requestObject);

            SimpleHttpRequest request = SimpleHttpRequest.create("POST", url);

            if(!token.isEmpty() ){
                request.addHeader("Authorization", "Bearer " + token.trim().replaceAll("(\\r|\\n)", ""));
            }
            request.addHeader("Content-Type", "application/json");

            headers.keySet().forEach(key -> {
                request.addHeader(key, headers.get(key));
            });
            request.setBody(jsonBody, ContentType.APPLICATION_JSON);

            return executeReactiveRequest(request)
                    .flatMap(response -> mapResponseBody(response, requestObject.getClass()));
        } catch (Exception e) {
            return Mono.error(e);
        }
    }

    private Mono<SimpleHttpResponse> executeReactiveRequest(SimpleHttpRequest request) {
        return Mono.create(sink -> httpAsyncClient.execute(request, new org.apache.hc.core5.concurrent.FutureCallback<>() {
            @Override
            public void completed(SimpleHttpResponse result) {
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

    private <T> Mono<T> mapResponseBody(SimpleHttpResponse response, Class<T> clazz) {
        return Mono.fromCallable(() -> objectMapper.readValue(response.getBodyText(), clazz));
    }
}