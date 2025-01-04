package com.ecobank.integration.fwa.cv.interoperability.payer.model.response.mjl;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class MJLSendMoneyTransferIdAcceptResponse {

    private String transferId;
    private String homeTransactionId;
    private String amountType;
    private String transactionType;
    private String note;
    private BigDecimal amount;
    private String currency;
    private String currentState;
    private Date initiatedTimeStamp;
    private String direction;
    private Map<String, String> extensionList;

    private SendMoneyResponse.Entity from;
    private SendMoneyResponse.Entity to;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor(force = true)
    static class Entity {
        private String idType;
        private String idValue;
        private String type;
        private String fspId;
        private String displayName;
        private Map<String, String> extensionList;
    }
}
