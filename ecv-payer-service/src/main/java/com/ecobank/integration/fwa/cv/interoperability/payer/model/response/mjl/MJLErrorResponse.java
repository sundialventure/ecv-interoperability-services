package com.ecobank.integration.fwa.cv.interoperability.payer.model.response.mjl;

import com.ecobank.integration.fwa.cv.interoperability.payer.model.dto.CommonResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.fcubs.common.HeaderResponse;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = false)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MJLErrorResponse extends CommonResponse {
    private String statusCode;
    private String message;
    private String localeMessage;
    private String detailedDescription;

    @JsonIgnore
    private String requestPayload;

    @JsonIgnore
    private String responsePayload;
}
/*
    "httpStatus": <long>,
    "code": <string>,
    "helpLink": <string>,
    "errorSequence": <string>,
    "msgUser": <string>
 */