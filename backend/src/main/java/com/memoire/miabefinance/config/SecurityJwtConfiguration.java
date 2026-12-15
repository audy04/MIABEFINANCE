package com.memoire.miabefinance.config;

import static com.memoire.miabefinance.security.SecurityUtils.JWT_ALGORITHM;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/**
 * Signature et vérification des jetons JWT (HMAC SHA-512).
 */
@Configuration
public class SecurityJwtConfiguration {

    private final ApplicationProperties applicationProperties;

    public SecurityJwtConfiguration(ApplicationProperties applicationProperties) {
        this.applicationProperties = applicationProperties;
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(getSecretKey()).macAlgorithm(JWT_ALGORITHM).build();
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(getSecretKey()));
    }

    private SecretKey getSecretKey() {
        String secret = applicationProperties.getSecurity().getJwt().getBase64Secret();
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("Le secret JWT est absent : définir la variable d'environnement JWT_BASE64_SECRET");
        }
        byte[] keyBytes = Base64.getDecoder().decode(secret.trim());
        return new SecretKeySpec(keyBytes, 0, keyBytes.length, JWT_ALGORITHM.getName());
    }
}
