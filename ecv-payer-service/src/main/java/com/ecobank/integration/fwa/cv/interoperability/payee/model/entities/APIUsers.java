package com.ecobank.integration.fwa.cv.interoperability.payee.model.entities;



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

/*
CREATE TABLE SLRSA.SLRSA_API_USERS (
      ID INT AUTO_INCREMENT PRIMARY KEY,
      USER_NAME VARCHAR(200) NOT NULL,
      SALT VARCHAR(200) DEFAULT (UUID()),
      ENC_PASS LONGTEXT NOT NULL,
      STATUS INT DEFAULT 0,
      LAST_ACCESS TIMESTAMP DEFAULT CURRENT_TIMESTAMP
  );
*/
