package com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs;


import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.common.FCUBSHeaderResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FCUBSCustomerEnquiryResponse {
    private FCUBSHeaderResponse headerResponse;
    private String  name;
    private String accountId;
    private String accountClass;
    private BigDecimal balance;
}
