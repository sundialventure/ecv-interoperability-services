package com.ecobank.integration.fwa.cv.interoperability.payer.model.response.mjl;


import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class MJLSendMoneyResponse {
    private String transferId;
    private String homeTransactionId;
    private String amountType;
    private String transactionType;
    private String note;
    private BigDecimal amount;
    private String currency;
    private String currentState;
    private Date initiatedTimestamp;
    private String direction;
    private Map<String, String> extensionList;

    private Entity from;
    private Entity to;

    @JsonIgnore
    private int responseCode;

    @JsonIgnore
    private String responseMessage;

}
