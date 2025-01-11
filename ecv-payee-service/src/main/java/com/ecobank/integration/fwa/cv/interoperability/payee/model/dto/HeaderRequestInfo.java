
package com.ecobank.integration.fwa.cv.interoperability.payee.model.dto;

//import javax.validation.constraints.NotNull;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HeaderRequestInfo {
    @NotNull
    private String requestId;
    private String requestType;
    @NotNull
    private String affiliateCode;
    @NotNull
    private String billerCode;
}
