package com.ecobank.integration.fwa.cv.interoperability.payer.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.lang.NonNull;

@Data
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class LoginRequest {

    @NonNull
    @NotBlank
    private String clientId;


    @NonNull
    @NotBlank
    private String clientSecret;

}
