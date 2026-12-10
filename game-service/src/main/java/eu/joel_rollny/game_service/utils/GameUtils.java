package eu.joel_rollny.game_service.utils;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.core.Authentication;

public final class GameUtils {

    private GameUtils() {}

    public static final String GAMES_ENDPOINT = "/api/v1/games";
    public static final String FAVOURITES_ENDPOINT = "/api/v1/favourites";
    public static final String PUBLISHERS_ENDPOINT = "/api/v1/publishers";
    public static final String CATEGORIES_ENDPOINT = "/api/v1/categories";
    public static final String DEVELOPERS_ENDPOINT = "/api/v1/developers";

    /**
     * Puts a JWT with the given subject into the security context, like the resource server filter would.
     * Used in tests.
     */
    public static void authenticateWithSubject(String subject, String... scopes) {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .subject(subject)
                .claim("scope", String.join(" ", scopes))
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

    /** True if the authenticated caller has the ADMIN role (the "roles" claim becomes ROLE_ADMIN in the converter). */
    public static boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
