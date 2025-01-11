package com.ecobank.integration.fwa.cv.interoperability.payee.model.request;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class TransferRequest {
    private String transferId;
    private String accountID;
    private String payeeFsp;
    private String payerFsp;
    private String note;
    private TransAmount transferAmount;
}
