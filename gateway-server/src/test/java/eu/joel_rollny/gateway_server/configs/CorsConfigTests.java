package eu.joel_rollny.gateway_server.configs;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CorsConfigTests {
    private static final String ORIGIN = "http://127.0.0.1:3000";

    private final CorsConfig corsConfig = new CorsConfig();

    private CorsConfiguration configFor(CorsConfigurationSource source, String path) {
        return source.getCorsConfiguration(MockServerWebExchange.from(MockServerHttpRequest.get(path).build()));
    }

    @Test
    void authRoutesAllowCredentialsButOtherApiRoutesDoNot() {
        CorsConfigurationSource source = corsConfig.corsConfigurationSource(List.of(ORIGIN));

        CorsConfiguration auth = configFor(source, "/api/v1/auth/signin");
        CorsConfiguration games = configFor(source, "/api/v1/games");

        assertNotNull(auth);
        assertNotNull(games);
        assertTrue(auth.getAllowCredentials());
        assertFalse(Boolean.TRUE.equals(games.getAllowCredentials()));
    }

    @Test
    void authRoutesKeepTheSameOriginsMethodsAndHeadersAsOtherApiRoutes() {
        CorsConfigurationSource source = corsConfig.corsConfigurationSource(List.of(ORIGIN));

        CorsConfiguration auth = configFor(source, "/api/v1/auth/signup");
        CorsConfiguration games = configFor(source, "/api/v1/games");

        assertEquals(games.getAllowedOrigins(), auth.getAllowedOrigins());
        assertEquals(games.getAllowedMethods(), auth.getAllowedMethods());
        assertEquals(games.getAllowedHeaders(), auth.getAllowedHeaders());
        assertEquals(games.getExposedHeaders(), auth.getExposedHeaders());
        assertEquals(games.getMaxAge(), auth.getMaxAge());
    }

    @Test
    void bearerRoutesNeverAllowCredentials() {
        CorsConfigurationSource source = corsConfig.corsConfigurationSource(List.of(ORIGIN));

        for (String path : List.of("/api/v1/reviews", "/oauth2/token", "/oauth2/jwks", "/userinfo",
                "/.well-known/openid-configuration", "/.well-known/oauth-authorization-server")) {
            CorsConfiguration config = configFor(source, path);
            assertNotNull(config, path);
            assertFalse(Boolean.TRUE.equals(config.getAllowCredentials()), path);
            assertEquals(List.of(ORIGIN), config.getAllowedOrigins(), path);
        }
    }

    @Test
    void authorizeEndpointHasNoCorsConfiguration() {
        CorsConfigurationSource source = corsConfig.corsConfigurationSource(List.of(ORIGIN));

        assertNull(configFor(source, "/oauth2/authorize"));
    }

    @Test
    void noOriginsMeansNoCorsConfigurationAtAll() {
        CorsConfigurationSource source = corsConfig.corsConfigurationSource(List.of());

        assertNull(configFor(source, "/api/v1/games"));
        assertNull(configFor(source, "/api/v1/auth/signin"));
    }

    @Test
    void blankOriginsAreIgnored() {
        CorsConfigurationSource source = corsConfig.corsConfigurationSource(List.of("", "  "));

        assertNull(configFor(source, "/api/v1/games"));
    }

    @Test
    void originsAreTrimmed() {
        CorsConfigurationSource source = corsConfig.corsConfigurationSource(List.of("  " + ORIGIN + "  "));

        assertEquals(List.of(ORIGIN), configFor(source, "/api/v1/games").getAllowedOrigins());
    }

    @Test
    void wildcardOriginIsRejected() {
        assertThrows(IllegalStateException.class,
                () -> corsConfig.corsConfigurationSource(List.of("*")));
    }
}