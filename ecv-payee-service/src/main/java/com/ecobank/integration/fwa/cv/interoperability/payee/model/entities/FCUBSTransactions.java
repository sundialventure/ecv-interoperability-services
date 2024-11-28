package com.ecobank.integration.fwa.cv.interoperability.payee.model.entities;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "transactions")
public class FCUBSTransactions {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "t_type")
    private String transType;

    @Column(name = "t_amount")
    private String transAmount;

    @Column(name = "receiving_fspId")
    private String receivingFspId;

    @Column(name = "sending_fspId")
    private String sendingFspId;

    @Column(name = "trans_note")
    private String transNote;

    @Column(name = "trans_date")
    private Timestamp transDate;


    @Column(name = "trans_id")
    private String transId;
}
