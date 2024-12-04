package com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs;


import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.BalanceEnquiryRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.TransAmount;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.TransferRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FCCUBSTransferRequest {
    private FCUBSHeaderRequest headerRequest;
    private String account;
    private BigDecimal amount;
    private String ccy;
    private String type;

    public static FCCUBSTransferRequest transformTransaction(String accountNo, String requestId, String affCode, BigDecimal amount, String ccy, String typeTrans) {
        FCCUBSTransferRequest fccubsTransferRequest = new FCCUBSTransferRequest();
        fccubsTransferRequest.setHeaderRequest(new FCUBSHeaderRequest(requestId, affCode));
        fccubsTransferRequest.setAccount(accountNo);
        fccubsTransferRequest.setCcy(ccy);
        fccubsTransferRequest.setAmount(amount);
        fccubsTransferRequest.setType(typeTrans);
        return fccubsTransferRequest;
    }

    public TransferRequest deTransformTransaction(FCCUBSTransferRequest request) {
        TransferRequest transferRequest = new TransferRequest();
        transferRequest.setAccountID(request.getAccount());
        transferRequest.setTransferAmount(new TransAmount(request.ccy,  request.amount.toString()));
        return transferRequest;
    }
}
