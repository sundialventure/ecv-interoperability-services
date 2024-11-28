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
@Table(name = "customer")
public class FCUBSCustomers {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "fname")
    private String fname;

    @Column(name = "mname")
    private String mname;

    @Column(name = "lname")
    private String lname;

    @Column(name = "phonenum")
    private String phonenum;

    @Column(name = "customerId")
    private String customerId;

    @Column(name = "create_time")
    private Timestamp create_time;


    @Column(name = "name")
    private String name;
}
