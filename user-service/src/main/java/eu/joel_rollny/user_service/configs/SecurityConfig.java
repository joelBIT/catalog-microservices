package eu.joel_rollny.user_service.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.*;

import static eu.joel_rollny.user_service.utils.ServiceUtils.*;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Every request goes through this chain. The oauth2ResourceServer() filter extracts the
     * "Authorization: Bearer <jwt>" header, hands the token to the JwtDecoder below, and, if it
     * is valid, builds an Authentication whose authorities come from the converter.
     * Missing or invalid tokens get 401 before any controller code runs.
     *
     * Note that the token here is the short-lived JWT minted by the API gateway. The opaque token
     * the external client holds never arrives, and if someone sends one directly it fails to parse
     * as a JWT and is rejected.
     */
    @Bean
    SecurityFilterChain apiFilterChain(HttpSecurity http, JwtAuthenticationConverter converter) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET,
                                "/actuator/health", USERS_ENDPOINT + "/**", PROFILES_ENDPOINT + "/**", ADDRESSES_ENDPOINT + "/**").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(rs -> rs.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)))
                // Stateless bearer-token API: no sessions, and CSRF protects cookie sessions, not this.
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(AbstractHttpConfigurer::disable); // stateless, bearer tokens only
        return http.build();
    }

    /**
     * THE VALIDATION STEP: the JWT from the gateway is checked locally, with no network call per request.
     *
     *  1. Signature: the decoder reads the "kid" in the JWT header, finds the matching public key in
     *     the gateway's JWKS (downloaded from trusted.jwk-set-uri, then cached and refreshed when an
     *     unknown kid shows up), and verifies the RS256 signature.
     *  2. Claims: the validator checks "exp" and "nbf" (not expired / not yet valid) and that "iss"
     *     equals the gateway's configured internal issuer.
     *
     * Anything failing results in a 401 with a WWW-Authenticate: Bearer error=invalid_token header.
     */
    @Bean
    JwtDecoder jwtDecoder(@Value("${trusted.jwk-set-uri}") String jwkSetUri,
                          @Value("${trusted.issuer}") String issuer) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuer));
        return decoder;
    }

    /**
     * Turns token claims into Spring Security authorities:
     *  - "scope" claim  -> SCOPE_api.read, SCOPE_internal, ...
     *  - "roles" claim (copied from auth-service's introspection response by the gateway) -> ROLE_USER, ...
     */
    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter scopes = new JwtGrantedAuthoritiesConverter();
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            List<GrantedAuthority> authorities = new ArrayList<>(scopes.convert(jwt));
            List<String> roles = jwt.getClaimAsStringList("roles");
            if (roles != null) {
                roles.forEach(role -> authorities.add(new SimpleGrantedAuthority(role)));
            }
            return authorities;
        });
        return converter;
    }
}
