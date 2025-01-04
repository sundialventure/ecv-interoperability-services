package com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl;


import com.ecobank.integration.fwa.cv.interoperability.payer.model.dto.FieldData;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
//@NoArgsConstructor(force = true)
public class MJLSendMoneyRequest {
    private String homeTransactionId;
    private Entity from;
    private Entity to;
    private String amountType;
    private String currency = "CVE";
    private String amount;
    private String transactionType = "TRANSFER";
    private String note;

    //private List<FieldData> formDataValues;



}
