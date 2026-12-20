package com.chmoreira.notifications;

import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.jwt.*;

@Configuration
public class VerificationConfig {
    @Bean
    JwtDecoder decoder(@Value("${jwt.public-key:file:../.local/public.pem}") Resource key) throws IOException {
        try (var stream = key.getInputStream()) {
            var decoder = NimbusJwtDecoder.withPublicKey(RsaKeyConverters.x509().convert(stream)).build();
            decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("user-service"));
            return decoder;
        }
    }
}
