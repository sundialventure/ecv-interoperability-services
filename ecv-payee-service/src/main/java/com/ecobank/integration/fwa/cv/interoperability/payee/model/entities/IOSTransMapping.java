package com.ecobank.integration.fwa.cv.interoperability.payee.model.entities;


import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;


@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "trans_mapping")
public class IOSTransMapping {
    @Id
    private Long id;

    @NotBlank
    @Column("trans_id")
    private String transId;

    @NotBlank
    @Column("trans_direction")
    private String transDirection;

    @NotBlank
    @Column("flexcube_id")
    private String flexId;

    @NotBlank
    @Column("request_id")
    private String requestId;

    @NotBlank
    @Column("status")
    private int status;

    @NotBlank
    @Column("trans_date")
    private java.time.LocalDateTime transDate;

}
