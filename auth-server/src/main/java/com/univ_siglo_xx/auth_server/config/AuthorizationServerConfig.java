package com.univ_siglo_xx.auth_server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;

@Configuration
public class AuthorizationServerConfig {

    @Bean
    public RegisteredClientRepository registeredClientRepository(JdbcTemplate jdbcTemplate) {
        // A partir de aquí, CADA operación de lectura/escritura de clientes
        // pasa por la tabla oauth2_registered_client. Ya no hay nada en memoria.
        return new JdbcRegisteredClientRepository(jdbcTemplate);
    }
}