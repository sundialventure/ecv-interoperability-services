package com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl;

import com.fasterxml.jackson.annotation.JsonInclude;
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

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String fspId;
}