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
@Table(name = "account")
public class FCUBSAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "account_no")
    private String accountNo;

    @Column(name = "customerid")
    private String customerId;

    @Column(name = "acctype")
    private String accType;

    @Column(name = "current_balance")
    private String currentBalance;

    @Column(name = "acct_name")
    private String acctName;

    @Column(name = "create_time")
    private Timestamp create_time;

}
