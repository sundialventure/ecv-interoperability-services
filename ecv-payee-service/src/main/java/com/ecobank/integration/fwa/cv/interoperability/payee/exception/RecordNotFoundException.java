package com.ecobank.integration.fwa.cv.interoperability.payee.exception;

public class RecordNotFoundException extends RuntimeException {
    public RecordNotFoundException(String message) {
        super(message);
    }
}
