package eu.joel_rollny.gateway_server.configs;

import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.time.Duration;
import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${gateway.cors.allowed-origins:}") List<String> allowedOrigins) {
        List<String> origins = allowedOrigins.stream()
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList();

        if (origins.contains("*")) {
            throw new IllegalStateException("gateway.cors.allowed-origins must list exact origins, never \"*\"");
        }

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        if (origins.isEmpty()) {
            return source; // no cross-origin browser calls allowed
        }

        // Token, discovery, jwks, userinfo and the resource APIs: bearer token in the
        // Authorization header, so no cookies are needed.
        CorsConfiguration bearerApi = createBearerApi(origins);

        // /signin sets the session cookie that /oauth2/authorize relies on, so a browser fetch() needs
        // credentials: "include". That requires allowCredentials=true and exact origins (enforced above).
        // UrlBasedCorsConfigurationSource returns the FIRST matching pattern, not the most specific one,
        // so this must be registered before /api/**.
        CorsConfiguration authApi = new CorsConfiguration(bearerApi);
        authApi.setAllowCredentials(true);
        source.registerCorsConfiguration("/api/v1/auth/**", authApi);

        source.registerCorsConfiguration("/api/**", bearerApi);
        source.registerCorsConfiguration("/oauth2/token", bearerApi);
        source.registerCorsConfiguration("/oauth2/jwks", bearerApi);
        source.registerCorsConfiguration("/userinfo", bearerApi);
        source.registerCorsConfiguration("/.well-known/openid-configuration", bearerApi);
        source.registerCorsConfiguration("/.well-known/oauth-authorization-server", bearerApi);

        // Deliberately absent: /oauth2/authorize. The browser is redirected there, never fetch()es it.
        return source;
    }

    private static @NonNull CorsConfiguration createBearerApi(List<String> origins) {
        CorsConfiguration bearerApi = new CorsConfiguration();
        bearerApi.setAllowedOrigins(origins);
        bearerApi.setAllowedMethods(List.of(
                HttpMethod.GET.name(), HttpMethod.POST.name(), HttpMethod.PUT.name(),
                HttpMethod.PATCH.name(), HttpMethod.DELETE.name(), HttpMethod.OPTIONS.name()));
        bearerApi.setAllowedHeaders(List.of(
                HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE, HttpHeaders.ACCEPT));
        bearerApi.setExposedHeaders(List.of(HttpHeaders.RETRY_AFTER, HttpHeaders.WWW_AUTHENTICATE));
        bearerApi.setAllowCredentials(false);
        bearerApi.setMaxAge(Duration.ofHours(1));
        return bearerApi;
    }
}