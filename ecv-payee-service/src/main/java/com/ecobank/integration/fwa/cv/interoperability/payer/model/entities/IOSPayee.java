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
@Table(name = "customer")
public class IOSPayee {

    @Id
    private Long id;

    @NotBlank
    private String fname;

    @NotBlank
    private String mname;

    @NotBlank
    private String lname;

    @NotBlank
    private String phonenum;

    @NotBlank
    private String customerId;

    @NotBlank
    private Timestamp create_time;

}
