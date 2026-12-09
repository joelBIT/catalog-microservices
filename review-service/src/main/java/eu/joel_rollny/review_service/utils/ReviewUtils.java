package eu.joel_rollny.review_service.utils;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public final class ReviewUtils {

    private ReviewUtils() {}

    public static final String REVIEWS_ENDPOINT = "/api/v1/reviews";
    public static final String USERNAME_UPDATED_EVENT = "USERNAME_UPDATED";

    /**
     * Puts a JWT with the given subject into the security context, like the resource server filter would.
     * Used in tests.
     */
    public static void authenticateWithSubject(String subject) {
        authenticateWithSubject(subject, "test-user");
    }

    /**
     * Puts a JWT with the given subject into the security context, like the resource server filter would.
     * Used in tests.
     */
    public static void authenticateWithSubject(String subject, String username) {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .subject(subject)
                .claim("scope", "api.write")
                .claim("preferred_username", username)
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }

    /**
     * The "sub" claim of the internal JWT is the user ID. A token without a numeric subject (for example a
     * client-credentials token, whose subject is a client id) does not belong to a user and is refused.
     */
    public static Long userId(Jwt jwt) {
        try {
            return Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException e) {
            throw new AccessDeniedException("Token does not belong to a user");
        }
    }

    /** The username the gateway copied into the internal JWT. A token without one cannot post reviews. */
    public static String username(Jwt jwt) {
        String name = jwt.getClaimAsString("preferred_username");
        if (name == null || name.isBlank()) {
            throw new AccessDeniedException("Token has no username");
        }
        return name;
    }
}
