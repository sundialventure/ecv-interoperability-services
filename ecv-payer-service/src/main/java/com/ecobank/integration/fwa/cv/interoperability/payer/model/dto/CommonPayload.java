
package com.ecobank.integration.fwa.cv.interoperability.payer.model.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommonPayload {
    private String createdBy;
    private String createdDate;
    private String updateBy;
    private String updateDate;
}
