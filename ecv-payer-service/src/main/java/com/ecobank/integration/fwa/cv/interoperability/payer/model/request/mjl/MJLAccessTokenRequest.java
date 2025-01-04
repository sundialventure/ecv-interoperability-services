package com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MJLAccessTokenRequest {

    private String clientId;
    private String clientSecret;

}
