package com.ecobank.integration.fwa.cv.interoperability.payer.model.request.fcubs;


import com.ecobank.integration.fwa.cv.interoperability.payer.model.dto.FieldData;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FCCUBSTransferRequest {
    private FCCUBSHeaderRequest headerRequest;
    private String account;
    private BigDecimal amount;
    private String ccy;
    private String type;
    private String narration;

    private List<FieldData> formDataValues;

    public static FCCUBSTransferRequest transformTransaction(String accountNo, String requestId, String affCode, BigDecimal amount, String ccy, String typeTrans, String narration) {
        FCCUBSTransferRequest fccubsTransferRequest = new FCCUBSTransferRequest();
        fccubsTransferRequest.setHeaderRequest(new FCCUBSHeaderRequest(requestId, affCode));
        fccubsTransferRequest.setAccount(accountNo);
        fccubsTransferRequest.setCcy(ccy);
        fccubsTransferRequest.setAmount(amount);
        fccubsTransferRequest.setType(typeTrans);
        fccubsTransferRequest.setNarration(narration);
        return fccubsTransferRequest;
    }


}
