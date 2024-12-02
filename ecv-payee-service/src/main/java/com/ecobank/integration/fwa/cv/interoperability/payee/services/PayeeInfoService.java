package com.ecobank.integration.fwa.cv.interoperability.payee.services;


import com.ecobank.integration.fwa.cv.interoperability.payee.utilities.Utilities;
import com.ecobank.integration.fwa.cv.interoperability.payee.clients.FCUBSClient;
import com.ecobank.integration.fwa.cv.interoperability.payee.exception.BadRequestException;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.PayeeInfoRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCUBSCustomerEnquiryRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.PayeeInfoResponse;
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
@Component("PayeeInfoService")
public class PayeeInfoService {


    @Autowired
    FCUBSClient client;

    @Autowired
    FCUBSCustomerEnquiryRequest fcubsCustomerEnquiryRequest;

    @Value("${affiliate.code}")
    private String affiliateCode;


    @Autowired
    private TokenService tokenService;

    public PayeeInfoResponse getPayeeInfo(PayeeInfoRequest request) throws Exception {
        log.info(request.toString());

        if (request.getPartyIdentifier().isEmpty()) {
            throw new BadRequestException("Party Identifier is required");
        }
        if (request.getPartyIdType().isEmpty()) {
            throw new BadRequestException("Party Id Type is required");
        }

        try{
            String token = tokenService.getToken();
            Pair<FCUBSCustomerEnquiryResponse, FCUBSErrorResponse> response = null;
            response = client.customerEnquiry(fcubsCustomerEnquiryRequest.transformBalanceEnquiry(request.getPartyIdentifier(), Utilities.genRefNumber(), affiliateCode), token);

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
            return buildErrorExceptionResponse(new FCUBSCustomerEnquiryResponse());
        }
        return buildErrorExceptionResponse(new FCUBSCustomerEnquiryResponse());
    }

    private PayeeInfoResponse buildSuccessResponse(FCUBSCustomerEnquiryResponse response) {
        return new PayeeInfoResponse();
    }

    private PayeeInfoResponse buildErrorResponse(FCUBSErrorResponse response) {
        return new PayeeInfoResponse();
    }

    private PayeeInfoResponse buildErrorExceptionResponse(FCUBSCustomerEnquiryResponse response) {
        return new PayeeInfoResponse();
    }

}
