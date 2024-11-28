package com.ecobank.integration.fwa.cv.interoperability.payee.model.response;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PayeeInfoResponse {

    private String  name;
    private String accountId;
}
