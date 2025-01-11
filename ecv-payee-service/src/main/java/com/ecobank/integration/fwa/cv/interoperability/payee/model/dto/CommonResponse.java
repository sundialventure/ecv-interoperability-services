
package com.ecobank.integration.fwa.cv.interoperability.payee.model.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommonResponse {
    private String resultCode;
    private String resultDescription;
    private String errorDescription;
    private boolean hasErrors;
    private boolean hasWarnings;
    private String trace;
    private List<CommonResponseError> error;
    private String responseCode;
}
