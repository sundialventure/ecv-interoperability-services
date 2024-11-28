package com.ecobank.integration.fwa.cv.interoperability.payee.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.lang.NonNull;

@Data
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class LoginRequest {

    @NonNull
    private String clientId;
    @NonNull
    private String clientSecret;

}
