package com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs;

import com.ecobank.integration.fwa.cv.interoperability.payee.model.dto.CommonResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.common.HeaderResponse;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper=false)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FCUBSErrorResponse extends CommonResponse {
    private HeaderResponse headerResponse;
    private Integer httpStatus;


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