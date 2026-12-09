package eu.joel_rollny.auth_service.configs;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import eu.joel_rollny.auth_service.repositories.AuthRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.security.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenClaimsContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

import java.net.URI;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Configuration
public class AuthorizationServerConfig {

    /**
     * Registered clients. In-memory is fine for a handful of known clients.
     * For anything dynamic, switch to JdbcRegisteredClientRepository
     * (and JdbcOAuth2AuthorizationService / JdbcOAuth2AuthorizationConsentService),
     * using the schema scripts shipped in the spring-security-oauth2-authorization-server jar.
     */
    @Bean
    RegisteredClientRepository registeredClientRepository(
            PasswordEncoder passwordEncoder,
            @Value("${auth.clients.web-redirect-uri}") String webRedirectUri,
            @Value("${auth.clients.service-secret}") String serviceSecret,
            @Value("${auth.clients.gateway-secret}") String gatewaySecret) {

        requireSafeRedirectUri(webRedirectUri);

        // 1) Public client for a browser SPA / mobile app: authorization code + PKCE, no secret.
        RegisteredClient webApp = RegisteredClient.withId("web-app-id")
                .clientId("web-app")
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .redirectUri(webRedirectUri)
                .scope(OidcScopes.OPENID)
                .scope(OidcScopes.PROFILE)
                // Lets this client request "email". /userinfo (UserInfoMapper) then returns the
                // email and email_verified claims for tokens that were granted this scope.
                .scope(OidcScopes.EMAIL)
                .scope("api.read")
                .scope("api.write")
                .clientSettings(ClientSettings.builder()
                        .requireProofKey(true)
                        .requireAuthorizationConsent(false)
                        .build())
                .tokenSettings(TokenSettings.builder()
                        .accessTokenTimeToLive(Duration.ofMinutes(10))
                        // Opaque ("reference") token: a random string that only means something
                        // to this server. Resource servers must introspect it.
                        .accessTokenFormat(OAuth2TokenFormat.REFERENCE)
                        .refreshTokenTimeToLive(Duration.ofDays(7))
                        .reuseRefreshTokens(false) // rotate refresh tokens
                        .build())
                .build();

        // 2) Confidential client for service-to-service calls: client credentials.
        RegisteredClient internalService = RegisteredClient.withId("internal-service-id")
                .clientId("internal-service")
                .clientSecret(passwordEncoder.encode(serviceSecret))
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .scope("internal")
                .tokenSettings(TokenSettings.builder()
                        .accessTokenTimeToLive(Duration.ofMinutes(5))
                        .accessTokenFormat(OAuth2TokenFormat.REFERENCE)
                        .build())
                .build();

        // 3) The API gateway. It authenticates to /oauth2/introspect with this client's credentials.
        //    A registered client needs at least one grant type; it is never meant to request tokens,
        //    so it has no scopes. Consider removing client_credentials once you move to JDBC clients
        //    and allow introspection another way.
        RegisteredClient apiGateway = RegisteredClient.withId("api-gateway-id")
                .clientId("api-gateway")
                .clientSecret(passwordEncoder.encode(gatewaySecret))
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .build();

        return new InMemoryRegisteredClientRepository(webApp, internalService, apiGateway);
    }

    /** Sets the issuer. Resource servers will point their issuer-uri at this value. */
    @Bean
    AuthorizationServerSettings authorizationServerSettings(@Value("${auth.issuer}") String issuer) {
        return AuthorizationServerSettings.builder().issuer(issuer).build();
    }

    @Bean
    OAuth2AuthorizationService authorizationService(JdbcOperations jdbcOperations, RegisteredClientRepository clients) {
        return new JdbcOAuth2AuthorizationService(jdbcOperations, clients);
    }

    /**
     * Signing key, published at /oauth2/jwks.
     *
     * DEV ONLY: generated at startup, so every restart invalidates all tokens and multiple
     * instances would each have a different key. In production load a persistent key from a
     * keystore or secret manager and publish old + new keys during rotation.
     */
    @Bean
    JWKSource<SecurityContext> jwkSource() {
        KeyPair keyPair = generateRsaKey();
        RSAKey rsaKey = new RSAKey.Builder((RSAPublicKey) keyPair.getPublic())
                .privateKey((RSAPrivateKey) keyPair.getPrivate())
                .keyID(UUID.randomUUID().toString())
                .build();
        return new ImmutableJWKSet<>(new JWKSet(rsaKey));
    }

    /**
     * Used by the /userinfo endpoint to validate tokens this server issued.
     */
    @Bean
    JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource) {
        return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
    }

    /**
     * Puts the user's roles into access tokens. Because access tokens are now opaque, this uses the
     * claims-context customizer (not JwtEncodingContext). The claims are stored server-side and returned
     * by the introspection endpoint, which is where the gateway reads them.
     */
    @Bean
    OAuth2TokenCustomizer<OAuth2TokenClaimsContext> tokenCustomizer(AuthRepository authRepository) {
        return context -> {
            if (!OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {
                return;
            }
            if (AuthorizationGrantType.CLIENT_CREDENTIALS.equals(context.getAuthorizationGrantType())) {
                return; // no user involved
            }
            Set<String> roles = context.getPrincipal().getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toSet());
            context.getClaims().claim("roles", roles);

            // The principal name is the user id. The username is looked up here so it is current at issue time
            // (a refresh-token grant runs this again).
            try {
                authRepository.findById(Long.parseLong(context.getPrincipal().getName()))
                        .ifPresent(user -> context.getClaims().claim("preferred_username", user.getUsername()));
            } catch (NumberFormatException ignored) {
                // not a user principal; no username claim
            }
        };
    }

    private static KeyPair generateRsaKey() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (Exception e) {
            throw new IllegalStateException("Could not generate RSA key", e);
        }
    }

    /**
     * Validates that the redirect URI is safe. It must be an exact URI (no wildcards), use https (except for loopback),
     * and not contain a fragment.
     */
    private static void requireSafeRedirectUri(String value) {
        URI uri;
        try {
            uri = URI.create(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("auth.clients.web-redirect-uri is not a valid URI", e);
        }

        String host = uri.getHost();
        boolean loopback = "127.0.0.1".equals(host) || "[::1]".equals(host);
        boolean httpsOk = "https".equals(uri.getScheme());

        if (!httpsOk && !(loopback && "http".equals(uri.getScheme()))) {
            throw new IllegalStateException(
                    "auth.clients.web-redirect-uri must use https (http is only allowed for 127.0.0.1 / [::1])");
        }
        if (uri.getFragment() != null) {
            throw new IllegalStateException("auth.clients.web-redirect-uri must not contain a fragment");
        }
        if (value.contains("*")) {
            throw new IllegalStateException("auth.clients.web-redirect-uri must be an exact URI, no wildcards");
        }
    }
}
