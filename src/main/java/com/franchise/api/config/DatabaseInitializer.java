package com.franchise.api.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.r2dbc.core.DatabaseClient;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * Initializes the database schema using schema.sql on application startup.
 * R2DBC does not support automatic schema initialization like JDBC,
 * so we manually read and execute the SQL script.
 */
@Configuration
public class DatabaseInitializer {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);

    @Bean
    ApplicationRunner initDatabase(DatabaseClient databaseClient) {
        return args -> {
            ClassPathResource resource = new ClassPathResource("schema.sql");
            byte[] bytes = resource.getInputStream().readAllBytes();
            String sql = new String(bytes, StandardCharsets.UTF_8);

            databaseClient.sql(sql)
                    .then()
                    .doOnSuccess(v -> log.info("✅ Database schema initialized successfully"))
                    .doOnError(e -> log.error("❌ Error initializing database schema: {}", e.getMessage()))
                    .subscribe();
        };
    }
}
