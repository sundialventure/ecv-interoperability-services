package com.ecobank.integration.fwa.cv.interoperability.payer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HeaderResponseInfo {
    private String requestId;
    private String affiliateCode;
    private String billerCode;
    private String responseCode;
    private String responseMessage;
}
