package com.ecobank.integration.fwa.cv.interoperability.payee.configuration;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
//import oracle.jdbc.pool.OracleDataSource;
import com.mysql.cj.jdbc.MysqlDataSource;


import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Objects;

@Data
@Slf4j
@Configuration
@ConfigurationProperties("mysql")
public class DBConfiguration {
    private String url;
    private String username;
    private String password;
    private String datasource;

    @Bean
    public DataSource dataSource1() throws SQLException {
        log.info("============== Initializing database ================");
        log.info("user: {}", getUsername());

        MysqlDataSource dataSource = new MysqlDataSource();
        dataSource.setURL(getUrl());
        dataSource.setUser(getUsername());
        dataSource.setPassword(getPassword());
        //dataSource.setImplicitCachingEnabled(true);
        dataSource.getConnection();
        return dataSource;
    }
}
