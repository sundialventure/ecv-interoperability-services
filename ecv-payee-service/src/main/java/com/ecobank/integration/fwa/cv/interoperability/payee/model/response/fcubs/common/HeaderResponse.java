package com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HeaderResponse {
    private String requestId;
    private String responseCode;
    private String responseMessage;
    private String affiliateCode;
}
