package com.ecobank.integration.fwa.cv.interoperability.payer.model.response.mjl;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class Entity {
    private String idType;
    private String idValue;
    private String type;
    private String fspId;
}