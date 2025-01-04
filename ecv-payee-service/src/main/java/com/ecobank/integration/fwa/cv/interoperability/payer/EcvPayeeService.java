package com.ecobank.integration.fwa.cv.interoperability.payer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;


@EnableCaching
@Slf4j
@SpringBootApplication
@EnableScheduling
public class EcvPayeeService {

	public static void main(String[] args) {

		SpringApplication.run(EcvPayeeService.class, args);

	}

}
