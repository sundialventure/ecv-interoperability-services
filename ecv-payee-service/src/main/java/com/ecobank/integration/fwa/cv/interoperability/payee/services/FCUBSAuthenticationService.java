package com.ecobank.integration.fwa.cv.interoperability.payee.services;


import com.ecobank.integration.fwa.cv.interoperability.payee.clients.FCUBSClient;
import com.ecobank.integration.fwa.cv.interoperability.payee.exception.BadRequestException;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.fcubs.FCUBSAccessTokenRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSAccessTokenResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.FCUBSErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.javatuples.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component("RSAAccessToken")
public class FCUBSAuthenticationService {


    @Autowired
    FCUBSClient client;

    @Autowired
    DBService logService;

    public Pair<FCUBSAccessTokenResponse, FCUBSErrorResponse> accessToken(FCUBSAccessTokenRequest request)  {
        log.info(request.toString());

        if (request.getUsername().isEmpty()) {
            throw new BadRequestException("User Name is required");
        }
        if (request.getPassword().isEmpty()) {
            throw new BadRequestException("Password is required");
        }


        try{
            return client.accessToken(request);
        }catch(Exception ex){
            log.error(ex.getMessage());
            //return new Pair<EDSAAccessTokenResponse, EDSAErrorResponse>(null, new EDSAErrorResponse());
        }


        return new Pair<FCUBSAccessTokenResponse, FCUBSErrorResponse>(null, null);
    }

}
