package com.chmoreira.userservice.config;

import java.security.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtConfig {
    public static final String ISSUER = "user-service";

    @Bean
    KeyPair localKeys() throws GeneralSecurityException {
        // Laboratório de instância única. Reiniciar invalida os tokens antigos.
        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }
}
