package com.ecobank.integration.fwa.cv.interoperability.payer.model.entities;



import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.Id;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Table;

import java.time.ZonedDateTime;

@EqualsAndHashCode
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "ecv_api_users")

public class APIUsers {

    @Id
    //@GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    //@Column(name = "USER_NAME")
    @NotBlank
    private String userName;

    //@Column(name = "SALT")
    @NotBlank
    private String salt;

    //@Column(name = "ENC_PASS")
    @NotBlank
    private String encPass;

    //@Column(name = "STATUS")
    @NotBlank
    private int status;

    //@Column(name = "LAST_ACCESS")
    @NotBlank
    private ZonedDateTime lastAccess;

}


