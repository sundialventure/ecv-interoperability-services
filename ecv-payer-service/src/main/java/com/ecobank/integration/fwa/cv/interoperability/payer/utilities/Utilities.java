package com.ecobank.integration.fwa.cv.interoperability.payer.utilities;

import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.async.methods.SimpleHttpResponse;

import java.util.Random;

@Slf4j
public class Utilities {

    /**
     * Generate 8 digits Request Id or billRefNo
     */
    public static String genRefNumber() {
        Random random = new Random();
        return String.valueOf(random.nextInt(99999999) + 1);
    }


    public static void logHTTPResponse(SimpleHttpResponse response, String URL) {
        log.info("URL {}", URL);
        log.info("API response {}", response.getBodyText());
        log.info("API status code {}", response.getCode());
        log.info("API headers {}", (Object) response.getHeaders());
    }

    public static void logHTTPRequest(String model) {
        log.info("API Request {}", model);
    }
}
