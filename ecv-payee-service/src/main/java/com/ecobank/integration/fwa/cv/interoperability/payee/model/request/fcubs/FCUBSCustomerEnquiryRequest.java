package com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs;


import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.BalanceEnquiryRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
@Component
public class FCUBSCustomerEnquiryRequest {
    private FCUBSHeaderRequest headerRequest;
    private String accountNo;
    private String phoneNum;

    public FCUBSCustomerEnquiryRequest transformBalanceEnquiry(String accountNo, String requestId, String affCode) {
        this.setHeaderRequest(new FCUBSHeaderRequest(requestId, affCode));
        this.setAccountNo(accountNo);
        return this;
    }

    public BalanceEnquiryRequest deTransformBalanceEnquiry(FCUBSCustomerEnquiryRequest request) {
        BalanceEnquiryRequest balanceEnquiryRequest = new BalanceEnquiryRequest();
        balanceEnquiryRequest.setAccountID(request.getAccountNo());
        return balanceEnquiryRequest;
    }
}
