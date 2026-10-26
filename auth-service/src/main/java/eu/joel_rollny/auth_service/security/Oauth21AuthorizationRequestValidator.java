package eu.joel_rollny.auth_service.security;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.endpoint.PkceParameterNames;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeRequestAuthenticationContext;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeRequestAuthenticationException;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeRequestAuthenticationToken;
import org.springframework.util.StringUtils;

/**
 * Extra checks on /oauth2/authorize for OAuth 2.1 (draft-ietf-oauth-v2-1, section 4.1.1):
 *  - code_challenge_method must be S256. "plain" is explicitly prohibited.
 *  - state is required. The draft only makes it optional when PKCE already provides CSRF
 *    protection (section 2.3.3); requiring it here is a deliberately stricter rule.
 *
 * code_challenge itself is already enforced by requireProofKey(true) on the public client.
 * Runs after the default validator, so client id, redirect URI (exact match) and scopes are
 * already validated and the error can safely be redirected back to the client.
 */
public final class Oauth21AuthorizationRequestValidator {
    private Oauth21AuthorizationRequestValidator() {}

    public static void validate(OAuth2AuthorizationCodeRequestAuthenticationContext context) {
        OAuth2AuthorizationCodeRequestAuthenticationToken request = context.getAuthentication();

        if (!StringUtils.hasText(request.getState())) {
            throw invalid(request, "state parameter is required");
        }

        Object method = request.getAdditionalParameters().get(PkceParameterNames.CODE_CHALLENGE_METHOD);
        if (!"S256".equals(method)) {
            throw invalid(request, "code_challenge_method must be S256");
        }
    }

    private static OAuth2AuthorizationCodeRequestAuthenticationException invalid(
            OAuth2AuthorizationCodeRequestAuthenticationToken request, String description) {
        OAuth2Error error = new OAuth2Error(OAuth2ErrorCodes.INVALID_REQUEST, description,
                "https://datatracker.ietf.org/doc/html/draft-ietf-oauth-v2-1#section-4.1.1");
        return new OAuth2AuthorizationCodeRequestAuthenticationException(error, request);
    }
}
