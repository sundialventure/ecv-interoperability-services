package com.ecobank.integration.fwa.cv.interoperability.payee.configuration;

import org.apache.hc.client5.http.impl.async.CloseableHttpAsyncClient;
import org.apache.hc.client5.http.impl.async.HttpAsyncClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ReactiveHttpClientConfig {

    @Bean
    public CloseableHttpAsyncClient httpAsyncClient() {
        CloseableHttpAsyncClient client = HttpAsyncClients.createDefault();
        client.start(); // Start the client
        return client;
    }
}