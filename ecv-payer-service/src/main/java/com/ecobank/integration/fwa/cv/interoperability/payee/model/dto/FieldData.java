package com.ecobank.integration.fwa.cv.interoperability.payee.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FieldData {
    private String fieldName;
    private String fieldValue;
    private String dataType;
}
