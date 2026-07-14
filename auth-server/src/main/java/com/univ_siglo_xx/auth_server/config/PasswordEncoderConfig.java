package com.univ_siglo_xx.auth_server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // DelegatingPasswordEncoder: usa BCrypt por defecto, pero sabe leer
        // hashes con prefijo {bcrypt}, {noop}, {scrypt}... si algún día migras.
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
