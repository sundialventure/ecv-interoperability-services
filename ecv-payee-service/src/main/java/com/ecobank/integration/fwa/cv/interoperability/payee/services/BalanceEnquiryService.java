package com.ecobank.integration.fwa.cv.interoperability.payee.services;


import com.ecobank.integration.fwa.cv.interoperability.payee.utilities.Utilities;
import com.ecobank.integration.fwa.cv.interoperability.payee.clients.FCUBSClient;
import com.ecobank.integration.fwa.cv.interoperability.payee.exception.BadRequestException;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.BalanceEnquiryRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCUBSCustomerEnquiryRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.BalanceEnquiryResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSCustomerEnquiryResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.javatuples.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@Component("BalanceEnquiryService")
public class BalanceEnquiryService {


    @Autowired
    FCUBSClient client;

    @Autowired
    private TokenService tokenService;

    @Value("${affiliate.code}")
    private String affiliateCode;

    @Value("${affiliate.ccy}")
    private String affiliateCcy;

    @Value("${affiliate.tran.type}")
    private String affiliateType;

    @Autowired
    FCUBSCustomerEnquiryRequest fcubsCustomerEnquiryRequest;

    public BalanceEnquiryResponse balanceEnquiry(BalanceEnquiryRequest request) throws Exception {
        log.info(request.toString());

        if (request.getAccountID().isEmpty()) {
            throw new BadRequestException("Account No is required");
        }
        String token = tokenService.getToken();

        try{
            Pair<FCUBSCustomerEnquiryResponse, FCUBSErrorResponse> response = null;
            response = client.customerEnquiry(fcubsCustomerEnquiryRequest.transformCustomerEnquiry(request.getAccountID(), Utilities.genRefNumber(), affiliateCode), token);

            //assert response != null;
            //log.info("EDSAGetBalanceResponse {}", response.getValue0().toString());
            if (response != null) {
                if (response.getValue0() != null) {
                    return buildSuccessResponse(response.getValue0());
                }
                if (response.getValue1() != null) {
                    return buildErrorResponse(response.getValue1());
                }
            }

        }catch (Exception ex){
            //ex.printStackTrace();
            log.error(ex.getMessage());
            return buildErrorExceptionResponse(new FCUBSErrorResponse());
        }
        return buildErrorExceptionResponse(new FCUBSErrorResponse());
    }


    private BalanceEnquiryResponse buildSuccessResponse(FCUBSCustomerEnquiryResponse response) {
        return new BalanceEnquiryResponse();
    }

    private BalanceEnquiryResponse buildErrorResponse(FCUBSErrorResponse response) {
        return new BalanceEnquiryResponse();
    }

    private BalanceEnquiryResponse buildErrorExceptionResponse(FCUBSErrorResponse response) {
        return new BalanceEnquiryResponse();
    }


}
