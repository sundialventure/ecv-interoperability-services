package com.ecobank.integration.fwa.cv.interoperability.payer.model.entities;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.ZonedDateTime;

@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "dfsps")
public class IOSDfsp {
    @Id
    //@GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    //@Column(name = "USER_NAME")
    @NotBlank
    @Column("dfsp_id")
    private String dfspId;

    //@Column(name = "SALT")
    @NotBlank
    @Column("dfsp_name")
    private String dfsp_name;

    //@Column(name = "ENC_PASS")
    @NotBlank
    @Column("create_time")
    private java.time.LocalDateTime create_time;

    //@Column(name = "STATUS")
    @NotBlank
    @Column("prefix")
    private java.time.LocalDateTime prefix;


}
