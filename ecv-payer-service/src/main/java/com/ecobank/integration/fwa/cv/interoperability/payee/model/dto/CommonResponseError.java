package com.ecobank.integration.fwa.cv.interoperability.payee.model.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommonResponseError {
    private String errorCode;
    private String errorDescription;
    private String errorSection;
    private String trace;
}
