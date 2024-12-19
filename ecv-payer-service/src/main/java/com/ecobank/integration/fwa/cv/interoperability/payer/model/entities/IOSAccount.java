package com.ecobank.integration.fwa.cv.interoperability.payer.model.entities;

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

@Table(name = "account")
public class IOSAccount {
    @Id
    private Long id;

    @NotBlank
    private String accountNo;

    @NotBlank
    private String customerId;

    @NotBlank
    private String accType;

    @NotBlank
    private String currentBalance;

    @NotBlank
    private String acctName;

    @NotBlank
    private Timestamp create_time;

}
