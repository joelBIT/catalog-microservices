package eu.joel_rollny.gateway_server.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.server.resource.introspection.ReactiveOpaqueTokenIntrospector;
import org.springframework.security.oauth2.server.resource.introspection.SpringReactiveOpaqueTokenIntrospector;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.web.cors.reactive.CorsConfigurationSource;

/*
 *    /login and /default-ui.css: browser front-ends and third-party apps send the user's browser to
 *    /oauth2/authorize, so the user needs a login page.
 *    /userinfo (GET and POST, needs the openid scope). PhantomTokenFilter passes the opaque token through
 *    for this path, because auth-service is the authorization server.
 *    CORS for the endpoints browser apps call with fetch(). NOT for /oauth2/authorize: the draft says
 *    CORS must not be supported there (section 3.1), the browser is redirected to it instead.
 *    Allowed origins come from gateway.cors.allowed-origins and are exact matches, never "*".
 */
@Configuration
@EnableWebFluxSecurity
public class GatewaySecurityConfig {
    private static final String READ = "SCOPE_api.read";
    private static final String WRITE = "SCOPE_api.write";
    private static final String OPENID = "SCOPE_openid";

    /**
     * STEP 1 of the phantom token pattern: authenticate the external request.
     *
     * The opaque-token filter takes "Authorization: Bearer <opaque>" and asks the introspector to
     * validate it. If auth-service says the token is inactive (expired, revoked, unknown) the
     * request is rejected with 401 here and never reaches an internal service.
     */
    @Bean
    SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http, ReactiveOpaqueTokenIntrospector introspector, CorsConfigurationSource corsConfigurationSource) {
        http.cors(cors -> cors.configurationSource(corsConfigurationSource))
                .authorizeExchange(ex -> ex
                        // The gateway's own endpoints.
                        .pathMatchers("/actuator/health", "/.well-known/internal-jwks.json").permitAll()
                        // Public routes to auth-service. Nobody has a token yet when registering, signing in,
                        // logging in or exchanging a code. Auth-service applies its own rules behind them.
                        .pathMatchers(HttpMethod.POST,
                                "/api/v1/auth/signup", "/api/v1/auth/signin", "/login",
                                "/oauth2/token", "/oauth2/authorize").permitAll()
                        .pathMatchers(HttpMethod.GET,
                                "/login", "/default-ui.css", "/oauth2/authorize", "/oauth2/jwks",
                                "/.well-known/openid-configuration", "/.well-known/oauth-authorization-server").permitAll()
                        // OIDC UserInfo: needs a valid token that was granted the openid scope.
                        .pathMatchers(HttpMethod.GET, "/userinfo").hasAuthority(OPENID)
                        .pathMatchers(HttpMethod.POST, "/userinfo").hasAuthority(OPENID)
                        // Public read-only catalogue data.
                        // TODO: decide whether /api/v1/users/** should really be public; it exposes user records.
                        .pathMatchers(HttpMethod.GET,
                                "/api/v1/games/**", "/api/v1/reviews/**", "/api/v1/profiles/**", "/api/v1/users/**").permitAll()
                        // Everything else under /api needs a valid opaque token AND the right scope.
                        .pathMatchers(HttpMethod.GET, "/api/**").hasAuthority(READ)
                        .pathMatchers(HttpMethod.POST, "/api/**").hasAuthority(WRITE)
                        .pathMatchers(HttpMethod.PUT, "/api/**").hasAuthority(WRITE)
                        .pathMatchers(HttpMethod.PATCH, "/api/**").hasAuthority(WRITE)
                        .pathMatchers(HttpMethod.DELETE, "/api/**").hasAuthority(WRITE)
                        // Anything else (for example /oauth2/introspect) is never reachable from outside.
                        .anyExchange().denyAll())
                .oauth2ResourceServer(rs -> rs.opaqueToken(opaque -> opaque.introspector(introspector)))
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance()) // stateless
                .csrf(ServerHttpSecurity.CsrfSpec::disable);

        return http.build();
    }

    /**
     * Calls POST {introspection-uri} with the token, authenticating as the "api-gateway" client
     * (HTTP Basic). Spring Security 7 builds the introspector with the builder API and encodes the
     * client id and secret itself, so pass them unencoded. The response is RFC 7662 JSON: active,
     * sub, scope, client_id, exp, plus the "roles" claim added by auth-service.
     *
     * Introspection happens once per external request. If you add a cache, keep it very short
     * (seconds): the cache lifetime is added to your revocation delay.
     */
    @Bean
    ReactiveOpaqueTokenIntrospector opaqueTokenIntrospector(
            @Value("${auth.introspection-uri}") String introspectionUri,
            @Value("${auth.client-id}") String clientId,
            @Value("${auth.client-secret}") String clientSecret) {
        return SpringReactiveOpaqueTokenIntrospector.withIntrospectionUri(introspectionUri)
                .clientId(clientId)
                .clientSecret(clientSecret)
                .build();
    }
}
