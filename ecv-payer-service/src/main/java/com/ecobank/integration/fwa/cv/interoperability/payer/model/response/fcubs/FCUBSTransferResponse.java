package com.ecobank.integration.fwa.cv.interoperability.payer.model.response.fcubs;

import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.fcubs.common.FCUBSHeaderResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FCUBSTransferResponse {
    private FCUBSHeaderResponse headerResponse;
    private BigDecimal amount;
    private BigDecimal fee;

    private String ccy;
    private String type;
    private String status;
    private String account;
    private String endToEndId;
    private String batchNo;
    private String transId;
}
