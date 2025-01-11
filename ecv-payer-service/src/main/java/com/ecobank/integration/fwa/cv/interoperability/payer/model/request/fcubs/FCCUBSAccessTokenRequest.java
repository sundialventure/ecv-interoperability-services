package com.ecobank.integration.fwa.cv.interoperability.payer.model.request.fcubs;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FCCUBSAccessTokenRequest {

    private String clientId;
    private String clientSecret;

}
