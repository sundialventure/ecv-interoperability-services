package com.ecobank.integration.fwa.cv.interoperability.payee.services;

import com.ecobank.integration.fwa.cv.interoperability.payee.configuration.DBConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.CallableStatement;
import java.sql.Connection;

@Service
@Slf4j
public class DBService {
    @Autowired
    private DBConfiguration dbConfiguration;

    public boolean isRequestIdExisting (String requestId) {
        try{

            return true;
        }catch (Exception e){
            log.error(e.getMessage());
            return false;
        }
    }

    private void logMessage(Object msgs){
        log.info("result: {}", msgs);
    }

    public void saveLog(String requestId, Object itasRequest, Object itasResponse){
        try{
            log.info(requestId);
        }catch (Exception e){
            log.error(e.getMessage());
        }
    }

    /*

     */
    public boolean logRequestResponse(String requestType, String requestPayload, String responsePayload, String status){
        try{
           return true;
        }catch (Exception e){
            log.error(e.getMessage());
        }
        return false;
    }





}
