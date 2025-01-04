package com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class Entity {
    private String idType = "MSISDN";
    private String idValue;
    private String type;
    private String fspId;
}