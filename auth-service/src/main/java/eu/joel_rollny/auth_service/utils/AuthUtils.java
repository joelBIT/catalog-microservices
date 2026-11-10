package eu.joel_rollny.auth_service.utils;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public final class AuthUtils {

    private AuthUtils() {}

    public static final String AUTH_ENDPOINT = "/api/v1/auth";

    /**
     * Puts a JWT with the given subject into the security context, like the resource server filter would.
     * Used in tests.
     */
    public static void authenticateWithSubject(String subject) {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .subject(subject)
                .claim("scope", "api.write")
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }
}
