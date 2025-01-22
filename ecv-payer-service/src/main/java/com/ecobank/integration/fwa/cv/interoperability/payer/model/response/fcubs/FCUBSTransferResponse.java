package com.ecobank.integration.fwa.cv.interoperability.payer.model.response.fcubs;

import com.ecobank.integration.fwa.cv.interoperability.payer.model.dto.FieldData;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.fcubs.common.FCUBSHeaderResponse;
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
public class FCUBSTransferResponse {
    private FCUBSHeaderResponse headerResponse;
    private BigDecimal amount;
    private String ccy;
    private String type;
    private String status;
    private String transId;
    private String firstName;
    private String lastName;
    private String displayName;
    private List<FieldData> formDataValues;
}
