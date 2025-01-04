package com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class MJLSendMoneyTransferIdRequest {
    private Boolean acceptParty;
    private BigDecimal amount;
    private Map<String, String> extensionList;

}
