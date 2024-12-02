package com.ecobank.integration.fwa.cv.interoperability.payee.controllers;


import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSCustomerEnquiryResponse;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class AccountBalanceController {

    @GetMapping("/api/v1/payee/balance_inquiry/{accountId}")
    public ResponseEntity<FCUBSCustomerEnquiryResponse> AccountBalance(@PathVariable("accountId") String accountId) {

        if (Strings.isNullOrEmpty(accountId)) {
            return ResponseEntity.status(401).build();
        }

        String acctName = "";
        String acctId = "";
        return ResponseEntity.ok().body(new FCUBSCustomerEnquiryResponse());
    }
}
