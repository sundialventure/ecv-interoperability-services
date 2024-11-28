package com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FCUBSCustomerEnquiryRequest {

    private String accountNo;
    private String phoneNum;

}
