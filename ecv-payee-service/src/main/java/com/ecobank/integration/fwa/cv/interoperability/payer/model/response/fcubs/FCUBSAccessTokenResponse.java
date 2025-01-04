package com.ecobank.integration.fwa.cv.interoperability.payer.model.response.fcubs;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FCUBSAccessTokenResponse {
    private String clientId;
    private String token;
    private long expiry;
    private String responseCode;
    private String responseMessage;
}
