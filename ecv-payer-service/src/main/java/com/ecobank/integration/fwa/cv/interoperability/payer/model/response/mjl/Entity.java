package com.ecobank.integration.fwa.cv.interoperability.payer.model.response.mjl;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor(force = true)
public class Entity {
    private String idType;
    private String idValue;
    private String type;
    private String fspId;
    private String displayName;
    private Map<String, String> extensionList;
}