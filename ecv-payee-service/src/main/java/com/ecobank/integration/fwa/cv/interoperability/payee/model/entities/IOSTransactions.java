package com.ecobank.integration.fwa.cv.interoperability.payee.model.entities;


import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.Id;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Table;

import java.sql.Timestamp;

@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "transactions")
public class IOSTransactions {
    @Id
    private Long id;

    @NotBlank
    private String transType;

    @NotBlank
    private String transAmount;

    @NotBlank
    private String receivingFspId;

    @NotBlank
    private String sendingFspId;

    @NotBlank
    private String transNote;

    @NotBlank
    private Timestamp transDate;


    @NotBlank
    private String transId;
}
