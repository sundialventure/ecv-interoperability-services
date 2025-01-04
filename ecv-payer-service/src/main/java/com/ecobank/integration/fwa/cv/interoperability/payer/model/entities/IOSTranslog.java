package com.ecobank.integration.fwa.cv.interoperability.payer.model.entities;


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
@Table(name = "trans_mapping")
public class IOSTranslog {

    @Id
    private Long id;

    @NotBlank
    @Column("INTERNAL_ID")
    private String internalId;

    @NotBlank
    @Column("REQUEST_ID")
    private String requestId;

    @NotBlank
    @Column("DATE_CREATED")
    private java.time.LocalDateTime dateCreated;


    @Column("DATE_UPDATED")
    private java.time.LocalDateTime dateUpdated;

    @NotBlank
    @Column("REQUEST_TYPE")
    private String requestType;

    @NotBlank
    @Column("REQUEST_PAYLOAD")
    private String requestPayload;

    @NotBlank
    @Column("RESP_PAYLOAD")
    private String respPayload;

    @NotBlank
    @Column("INSTPYMT_REQUEST")
    private String instPymtRequest;

    @NotBlank
    @Column("INSTPYMT_RESPONSE")
    private String instPymtResponse;

    @NotBlank
    @Column("STATUS")
    private String status;

    @NotBlank
    @Column("T_STATUS")
    private String t_status;
}




/*
`ID` int NOT NULL AUTO_INCREMENT,
  `INTERNAL_ID` varchar(200) DEFAULT (uuid()),
  `DATE_CREATED` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `DATE_UPDATED` timestamp NULL DEFAULT NULL,
  `REQUEST_ID` varchar(500) NOT NULL,
  `REQUEST_TYPE` varchar(20) NOT NULL,
  `REQ_PAYLOAD` longtext NOT NULL,
  `RESP_PAYLOAD` longtext NOT NULL,
  `INSTPYMT_REQUEST` longtext,
  `INSTPYMT_RESPONSE` longtext,
  `STATUS` varchar(20) DEFAULT NULL,
  `T_STATUS` varchar(20) DEFAULT NULL,
  `REFERENCE_NO` varchar(50) DEFAULT NULL,
 */