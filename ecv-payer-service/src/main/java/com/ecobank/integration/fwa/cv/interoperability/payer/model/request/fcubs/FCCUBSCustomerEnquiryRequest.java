package com.ecobank.integration.fwa.cv.interoperability.payer.model.request.fcubs;


import com.ecobank.integration.fwa.cv.interoperability.payer.model.dto.FieldData;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
@Component
public class FCCUBSCustomerEnquiryRequest {
    private FCCUBSHeaderRequest headerRequest;
    private String account;
    private String phoneNum;
    private List<FieldData> formDataValues;

    public FCCUBSCustomerEnquiryRequest transformCustomerEnquiry(String accountNo, String requestId, String affCode) {
        this.setHeaderRequest(new FCCUBSHeaderRequest(requestId, affCode));
        this.setAccount(accountNo);
        return this;
    }


}
