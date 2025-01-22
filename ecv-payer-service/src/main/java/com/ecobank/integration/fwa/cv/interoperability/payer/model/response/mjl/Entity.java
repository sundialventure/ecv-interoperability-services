package com.ecobank.integration.fwa.cv.interoperability.payer.model.response.mjl;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor(force = true)
public class Entity {
    private String idType;
    private String idValue;
    private String type;
    private String fspId;
    private String displayName;
    private String firstName;
    private String lastName;
    private List<LinkedHashMap<String, String>> extensionList;
}