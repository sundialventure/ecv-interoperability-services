package com.ecobank.integration.fwa.cv.interoperability.payer.utilities;

import io.r2dbc.spi.ConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.r2dbc.connection.init.CompositeDatabasePopulator;
import org.springframework.r2dbc.connection.init.ConnectionFactoryInitializer;
import org.springframework.stereotype.Component;

@Component
public class RDBCInitializer {
    @Bean
    public ConnectionFactoryInitializer initializerRDBS(ConnectionFactory connectionFactory) {

        ConnectionFactoryInitializer initializer = new ConnectionFactoryInitializer();
        initializer.setConnectionFactory(connectionFactory);

        CompositeDatabasePopulator populator = new CompositeDatabasePopulator();

        //populator.addPopulators(new ResourceDatabasePopulator(new ClassPathResource("sql/data.sql")));
        //populator.addPopulators(new ResourceDatabasePopulator(new ClassPathResource("schema.sql")));
        initializer.setDatabasePopulator(populator);

        return initializer;
    }
}
