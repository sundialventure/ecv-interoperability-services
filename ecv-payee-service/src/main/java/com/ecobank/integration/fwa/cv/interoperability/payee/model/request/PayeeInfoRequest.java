package com.ecobank.integration.fwa.cv.interoperability.payee.model.request;


import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class PayeeInfoRequest {
    private String partyIdType;
    private String partyIdentifier;


    @JsonIgnore
    private String authToken;


}
