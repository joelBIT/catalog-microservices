package eu.joel_rollny.gateway_server.configs;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.UUID;

/**
 * The gateway's own signing key, used only for the short-lived internal JWTs.
 * It is separate from auth-service's key: internal services trust the gateway's key for
 * internal tokens, and a token signed by anyone else is rejected.
 *
 * DEV ONLY: generated at startup, so a restart changes the key (internal services re-fetch the
 * JWKS when they see an unknown kid, so this is survivable) and several gateway instances would
 * each have a different key. In production load a persistent key from a secret manager and share it
 * across instances.
 */
@Configuration
public class InternalJwtConfig {

    @Bean
    RSAKey internalSigningKey() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            KeyPair keyPair = generator.generateKeyPair();
            return new RSAKey.Builder((RSAPublicKey) keyPair.getPublic())
                    .privateKey((RSAPrivateKey) keyPair.getPrivate())
                    .keyID(UUID.randomUUID().toString())
                    .build();
        } catch (Exception e) {
            throw new IllegalStateException("Could not generate RSA key", e);
        }
    }

    @Bean
    JWKSource<SecurityContext> internalJwkSource(RSAKey internalSigningKey) {
        return new ImmutableJWKSet<>(new JWKSet(internalSigningKey));
    }

    @Bean
    JwtEncoder internalJwtEncoder(JWKSource<SecurityContext> internalJwkSource) {
        return new NimbusJwtEncoder(internalJwkSource);
    }
}