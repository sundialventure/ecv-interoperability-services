package com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs;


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
}
