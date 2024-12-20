package com.ecobank.integration.fwa.cv.interoperability.payee.model.entities;


import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.Id;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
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
    @Column("t_type")
    private String transType;

    @NotBlank
    @Column("t_amount")
    private String transAmount;

    @NotBlank
    @Column("receiving_fspid")
    private String receivingFspId;

    @NotBlank
    @Column("sending_fspid")
    private String sendingFspId;

    @NotBlank
    @Column("trans_note")
    private String transNote;

    @NotBlank
    @Column("trans_date")
    private Timestamp transDate;


    @NotBlank
    @Column("trans_id")
    private String transId;

    @NotBlank
    @Column("corr_trans_id")
    private String corrTransId;

}
