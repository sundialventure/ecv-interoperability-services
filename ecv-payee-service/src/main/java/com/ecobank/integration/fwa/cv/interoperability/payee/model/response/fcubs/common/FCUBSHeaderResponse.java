package com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.common;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FCUBSHeaderResponse {
    private String requestId;
    private String affiliateCode;
    private String responseCode;
    private String responseMessage;
    private String status;
}
