package com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs;

import com.ecobank.integration.fwa.cv.interoperability.payee.model.dto.CommonResponse;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FCUBSErrorResponse extends CommonResponse {
    private Long httpStatus;
    private String code;
    private String helpLink;
    private String errorSequence;
    private String msgUser;
    private String msgDeveloper;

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