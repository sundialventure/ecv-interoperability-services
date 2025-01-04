package com.ecobank.integration.fwa.cv.interoperability.payer.model.response;


import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.fcubs.common.HeaderResponse;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PayeeInfoResponse {

    private HeaderResponse headerResponse;

    private String  name;
    private String accountId;


    @Schema(hidden = true)
    @JsonIgnore
    private boolean success;


    @Schema(hidden = true)
    @JsonIgnore
    private int httpStatus;
}
