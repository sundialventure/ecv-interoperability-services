package com.ecobank.integration.fwa.cv.interoperability.payer.services;


import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.fcubs.FCCUBSAccessTokenRequest;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.fcubs.FCCUBSAccessTokenRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class TokenService {

    @Value("${fcubs.webservice.customer.clientid}")
    private String username;

    @Value("${fcubs.webservice.customer.secret}")
    private String password;

    @Autowired
    AuthenticateService accessTokenService;

    @Autowired
    FCUBSAuthenticationService fcubsAuthenticationService;

    private final RedisTemplate<String, String> redisTemplate;

    public TokenService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // Store token with expiration
    public void saveToken(String token, long expirationTimeInSeconds) {
        redisTemplate.opsForValue().set(token, "valid", expirationTimeInSeconds, TimeUnit.SECONDS);
    }

    // Check if token is valid
    public boolean isTokenValid(String token) {
        return redisTemplate.hasKey(token);
    }

    // Invalidate token
    public void invalidateToken(String token) {
        redisTemplate.delete(token);
    }

    @Cacheable("tokens")
    public String getCachedToken(String userId) {
        return redisTemplate.opsForValue().get("accessToken:" + userId);
    }

    public String getApiToken() throws ExecutionException, InterruptedException {
        String token = redisTemplate.opsForValue().get("apiToken");
        if (token != null) {
            return token;
        }
        return fetchAndCacheApiToken().block();
    }

    public Mono<String> fetchAndCacheApiToken() throws ExecutionException, InterruptedException {
        var token = accessTokenService.GenerateRS256Token(username+"@ecobank.com", username);

        if(token.getValue0() != null){
            String newToken = token.getValue0(); // API call to get token
            redisTemplate.opsForValue().set("apiToken", newToken, 3600, TimeUnit.SECONDS); // Cache for 1 hour
            return Mono.just(token.getValue0());
        }
        return Mono.just("");
    }

    public Mono<String> fetchFCCAndCacheApiToken() throws ExecutionException, InterruptedException {
        return fcubsAuthenticationService.accessToken(new FCCUBSAccessTokenRequest(username, password)).map(tokenResponse -> {
            if(tokenResponse.getValue0() != null){
                String newToken = tokenResponse.getValue0().getToken(); // API call to get token
                redisTemplate.opsForValue().set("apiToken", newToken, 3600, TimeUnit.SECONDS); // Cache for 1 hour
                return newToken;
            }
            return "";
        }).onErrorResume(Mono::error);

    }

    public String getToken() throws ExecutionException, InterruptedException {
        String token = getApiToken();

        if (!isTokenValid(token)) {
            log.info ("Token is invalid or expired");
            return fetchAndCacheApiToken().block();
        }
        return token;
    }

    public String getFCCToken() throws ExecutionException, InterruptedException {
        String token = getApiToken();

        if (!isTokenValid(token)) {
            log.info ("Token is invalid or expired");
            return fetchFCCAndCacheApiToken().block();
        }
        return token;
    }
}
