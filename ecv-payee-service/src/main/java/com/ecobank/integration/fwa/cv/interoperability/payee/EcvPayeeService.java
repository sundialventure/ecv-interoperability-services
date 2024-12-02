package com.ecobank.integration.fwa.cv.interoperability.payee;

import io.r2dbc.spi.ConnectionFactoryProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

import java.util.ServiceLoader;


@EnableCaching
@Slf4j
@SpringBootApplication
public class EcvPayeeService {

	public static void main(String[] args) {

		SpringApplication.run(EcvPayeeService.class, args);

	}

}
