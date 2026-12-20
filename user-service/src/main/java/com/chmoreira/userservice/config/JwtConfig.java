package com.chmoreira.userservice.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import java.security.*;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import java.security.interfaces.RSAPublicKey;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtConfig {
    public static final String ISSUER = "user-service";

    @Bean
    @Profile("!test")
    KeyPair localKeys(@Value("${jwt.public-key:file:../.local/public.pem}") Resource publicKey,
                      @Value("${jwt.private-key:file:../.local/private.pem}") Resource privateKey) throws IOException {
        try (var pub = publicKey.getInputStream(); var secret = privateKey.getInputStream()) {
            return new KeyPair(RsaKeyConverters.x509().convert(pub), RsaKeyConverters.pkcs8().convert(secret));
        }
    }

    @Bean
    @Profile("test")
    KeyPair testKeys() throws GeneralSecurityException {
        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    @Bean
    JwtEncoder encoder(KeyPair keys) {
        var key = new RSAKey.Builder((RSAPublicKey) keys.getPublic())
                .privateKey(keys.getPrivate()).build();
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(key)));
    }

    @Bean
    JwtDecoder decoder(KeyPair keys) {
        var decoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) keys.getPublic()).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
        return decoder;
    }
}
