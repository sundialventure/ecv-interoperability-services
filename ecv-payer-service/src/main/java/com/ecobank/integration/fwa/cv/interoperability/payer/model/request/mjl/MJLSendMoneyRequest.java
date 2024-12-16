package com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class MJLSendMoney {
    private String homeTransactionId;
    private Entity from;
    private Entity to;
    private String amountType;
    private String currency;
    private String amount;
    private String transactionType;
    private String note;



    @Data
    @AllArgsConstructor
    @NoArgsConstructor(force = true)
    static class Entity {
        private String idType;
        private String idValue;
        private String type;
        private String fspId;
    }
}
