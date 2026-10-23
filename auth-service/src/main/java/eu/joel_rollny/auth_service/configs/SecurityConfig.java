package eu.joel_rollny.auth_service.configs;

import eu.joel_rollny.auth_service.repositories.AuthRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

import java.util.Locale;

import static eu.joel_rollny.auth_service.utils.AuthUtils.AUTH_ENDPOINT;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Chain 1: the OAuth2 / OIDC protocol endpoints
     * (/oauth2/authorize, /oauth2/token, /oauth2/jwks, /.well-known/..., /userinfo, ...).
     * When a browser hits /oauth2/authorize unauthenticated, it is sent to the login form.
     */
    @Bean
    @Order(1)
    SecurityFilterChain authorizationServerFilterChain(HttpSecurity http) {
        http.oauth2AuthorizationServer(authorizationServer -> {
                    http.securityMatcher(authorizationServer.getEndpointsMatcher());
                    authorizationServer.oidc(Customizer.withDefaults());
                })
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .exceptionHandling(ex -> ex.defaultAuthenticationEntryPointFor(
                        new LoginUrlAuthenticationEntryPoint("/login"),
                        new MediaTypeRequestMatcher(MediaType.TEXT_HTML)))
                // Needed for /userinfo and dynamic client registration, which take bearer tokens.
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
                .formLogin(Customizer.withDefaults())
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
    UserDetailsService userDetailsService(AuthRepository authRepository) {
        return username -> authRepository.findByEmail(username.trim().toLowerCase(Locale.ROOT))
                .map(u -> org.springframework.security.core.userdetails.User.withUsername(u.getEmail())
                        .password(u.getPasswordHash())
                        .authorities("ROLE_ADMIN")
                        //.authorities("ROLE_" + u.getRoles().toUpperCase(Locale.ROOT))
                        .disabled(!u.isEnabled())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));
    }

    @Bean
    AuthenticationManager authenticationManager(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }
}
