package com.ecobank.integration.fwa.cv.interoperability.payer.model.request;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class TransAmount {
    private String currency;
    private String amount;
}
