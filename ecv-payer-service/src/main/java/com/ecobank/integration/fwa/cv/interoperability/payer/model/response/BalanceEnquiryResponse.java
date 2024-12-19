package com.ecobank.integration.fwa.cv.interoperability.payer.model.response;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class BalanceEnquiryResponse {
    private BigDecimal balance;
}
