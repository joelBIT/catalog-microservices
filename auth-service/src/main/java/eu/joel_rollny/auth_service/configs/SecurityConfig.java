package eu.joel_rollny.auth_service.configs;

import eu.joel_rollny.auth_service.security.Oauth21AuthorizationRequestValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeRequestAuthenticationProvider;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeRequestAuthenticationValidator;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

import static eu.joel_rollny.auth_service.utils.AuthUtils.AUTH_ENDPOINT;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Chain 1: the OAuth2 / OIDC protocol endpoints.
     * An unauthenticated /oauth2/authorize request now gets 401, which tells the API client
     * to call POST /api/v1/auth/signin first and then repeat the authorize request.
     */
    @Bean
    @Order(1)
    SecurityFilterChain authorizationServerFilterChain(HttpSecurity http) {
        http.oauth2AuthorizationServer(authorizationServer -> {
            http.securityMatcher(authorizationServer.getEndpointsMatcher());
            authorizationServer.oidc(Customizer.withDefaults());

            // OAuth 2.1: S256 only (draft section 4.1.1) and a mandatory state parameter.
            // The default validator (redirect_uri exact match, scopes) runs first.
            authorizationServer.authorizationEndpoint(endpoint -> endpoint.authenticationProviders(providers ->
                providers.stream()
                        .filter(OAuth2AuthorizationCodeRequestAuthenticationProvider.class::isInstance)
                        .map(OAuth2AuthorizationCodeRequestAuthenticationProvider.class::cast)
                        .forEach(provider -> provider.setAuthenticationValidator(
                                new OAuth2AuthorizationCodeRequestAuthenticationValidator()
                                        .andThen(Oauth21AuthorizationRequestValidator::validate)))));
        })
        .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
        .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
        // Needed for /userinfo and dynamic client registration, which take bearer tokens.
        // NOTE: access tokens are opaque, so /userinfo cannot validate them with this JWT setup.
        // Either switch this to opaqueToken(...) with an introspector or drop /userinfo.
        .oauth2ResourceServer(rs -> rs.jwt(Customizer.withDefaults()));

        return http.build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http, @Value("${gateway.internal-jwks-uri}") String jwksUri, @Value("${gateway.internal-issuer}") String issuer) {

        // Built here, not as a @Bean: a second JwtDecoder bean would clash with the one chain 1 use.
        NimbusJwtDecoder internalDecoder = NimbusJwtDecoder.withJwkSetUri(jwksUri).build();
        internalDecoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuer));

        http.csrf(csrf -> csrf.ignoringRequestMatchers(AUTH_ENDPOINT + "/signup", AUTH_ENDPOINT + "/signin"))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(AUTH_ENDPOINT + "/signup", AUTH_ENDPOINT + "/signin").permitAll()
                        .requestMatchers("/login", "/default-ui.css", "/error", "/actuator/health").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(rs -> rs.jwt(jwt -> jwt.decoder(internalDecoder)));
        return http.build();
    }

    /**
     * Where the authenticated SecurityContext is stored between requests: the HTTP session.
     */
    @Bean
    SecurityContextRepository securityContextRepository() {
        return new DelegatingSecurityContextRepository(new RequestAttributeSecurityContextRepository(), new HttpSessionSecurityContextRepository());
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }
}
