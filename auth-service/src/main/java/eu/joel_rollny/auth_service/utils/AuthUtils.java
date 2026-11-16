package eu.joel_rollny.auth_service.utils;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public final class AuthUtils {

    private AuthUtils() {}

    public static final String AUTH_ENDPOINT = "/api/v1/auth";
    public static final String EMAIL_UPDATED_EVENT = "EMAIL_UPDATED";
    public static final String USER_CREATED_EVENT = "USER_CREATED";
    public static final String USERNAME_UPDATED_EVENT = "USERNAME_UPDATED";
    public static final String ROLES_CHANGED_EVENT = "ROLES_CHANGED";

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

    /**
     * The "sub" claim of the internal JWT is the user ID. A token without a numeric subject (for example a
     * client-credentials token, whose subject is a client id) does not belong to a user and is refused.
     */
    public static long userId(Jwt jwt) {
        try {
            return Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException e) {
            throw new AccessDeniedException("Token does not belong to a user");
        }
    }
}
