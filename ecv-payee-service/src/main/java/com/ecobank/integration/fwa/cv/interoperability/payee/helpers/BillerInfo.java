package com.ecobank.integration.fwa.cv.interoperability.payee.helpers;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Component
public class BillerInfo {
    long TOKEN_EXPIRY;
    String SERVICE_NAME;
    String TOKEN_ISSUER;
    String DESCRIPTION;
    String PRIVATE_KEY;
    String PUBLIC_KEY;
    String USER_NAME;
}