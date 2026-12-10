package eu.joel_rollny.auth_service.configs;

import eu.joel_rollny.auth_service.security.Oauth21AuthorizationRequestValidator;
import eu.joel_rollny.auth_service.security.SessionSecurity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeRequestAuthenticationProvider;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeRequestAuthenticationValidator;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.OpaqueTokenAuthenticationProvider;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.context.*;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static eu.joel_rollny.auth_service.utils.AuthUtils.AUTH_ENDPOINT;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    @Order(1)
    SecurityFilterChain authorizationServerFilterChain(HttpSecurity http, UserInfoMapper userInfoMapper, OpaqueTokenIntrospector introspector, SessionSecurity sessionSecurity) {
        // text/html (a browser) -> login page. The wildcard */* sent by API tools is ignored on purpose,
        // otherwise Bruno or curl would be redirected to an HTML page too.
        MediaTypeRequestMatcher browserRequests = new MediaTypeRequestMatcher(MediaType.TEXT_HTML);
        browserRequests.setIgnoredMediaTypes(Set.of(MediaType.ALL));
        AuthenticationManager opaqueTokenAuthenticationManager = new ProviderManager(new OpaqueTokenAuthenticationProvider(introspector));

        http.oauth2AuthorizationServer(authorizationServer -> {
                    http.securityMatcher(authorizationServer.getEndpointsMatcher());

                    authorizationServer.oidc(oidc -> oidc
                            .userInfoEndpoint(userInfo -> userInfo.userInfoMapper(userInfoMapper)));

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
                .exceptionHandling(ex -> ex
                        .defaultAuthenticationEntryPointFor(new LoginUrlAuthenticationEntryPoint("/login"), browserRequests)
                        .defaultAuthenticationEntryPointFor(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), AnyRequestMatcher.INSTANCE))
                // /userinfo and dynamic client registration take bearer tokens. Access tokens are opaque, so they
                // are checked by the AuthorizationServerOpaqueTokenIntrospector bean (a direct lookup in the
                // OAuth2AuthorizationService), not as JWTs.
                .oauth2ResourceServer(rs -> rs
                        .jwt(jwt -> jwt.authenticationManager(opaqueTokenAuthenticationManager)))
                .addFilterAfter(new StaleSessionFilter(sessionSecurity), SecurityContextHolderFilter.class);

        return http.build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationConverter converter,
                                                   @Value("${gateway.internal-jwks-uri}") String jwksUri,
                                                   @Value("${gateway.internal-issuer}") String issuer,
                                                   SessionSecurity sessionSecurity,
                                                   SessionStampingSuccessHandler successHandler) {

        // Built here, not as a @Bean: a second JwtDecoder bean would clash with the one chain 1 uses.
        NimbusJwtDecoder internalDecoder = NimbusJwtDecoder.withJwkSetUri(jwksUri).build();
        internalDecoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuer));

        http.csrf(csrf -> csrf.ignoringRequestMatchers(AUTH_ENDPOINT + "/signup", AUTH_ENDPOINT + "/signin"))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(AUTH_ENDPOINT + "/signup", AUTH_ENDPOINT + "/signin").permitAll()
                        .requestMatchers("/login", "/default-ui.css", "/error", "/actuator/health").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form.successHandler(successHandler))
                .oauth2ResourceServer(rs -> rs.jwt(jwt -> jwt.decoder(internalDecoder).jwtAuthenticationConverter(converter)))
                .addFilterAfter(new StaleSessionFilter(sessionSecurity), SecurityContextHolderFilter.class);
        return http.build();
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter scopes = new JwtGrantedAuthoritiesConverter();
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            List<GrantedAuthority> authorities = new ArrayList<>(scopes.convert(jwt));
            List<String> roles = jwt.getClaimAsStringList("roles");
            if (roles != null) {
                roles.forEach(role -> authorities.add(new SimpleGrantedAuthority(role))); // already "ROLE_ADMIN"
            }
            return authorities;
        });
        return converter;
    }

    /**
     * Where the authenticated SecurityContext is stored between requests: the HTTP session.
     * /signin and the login form save the context here, and /oauth2/authorize reads it.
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
