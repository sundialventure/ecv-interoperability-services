package com.ecobank.integration.fwa.cv.interoperability.payee.model.response;


import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PayeeInfoResponse {

    private String  name;
    private String accountId;


    @Schema(hidden = true)
    @JsonIgnore
    private boolean success;


    @Schema(hidden = true)
    @JsonIgnore
    private int httpStatus;
}
