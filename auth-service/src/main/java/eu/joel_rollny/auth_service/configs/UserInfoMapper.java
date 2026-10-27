package eu.joel_rollny.auth_service.configs;

import eu.joel_rollny.auth_service.domain.User;
import eu.joel_rollny.auth_service.repositories.AuthRepository;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.oidc.authentication.OidcUserInfoAuthenticationContext;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.function.Function;

/**
 * Builds the /userinfo response from the user table, so the data is current (for example after a username
 * or email change) and limited to what the access token's scopes allow:
 *   openid  -> sub (always)
 *   profile -> preferred_username
 *   email   -> email, email_verified
 *
 * "sub" is the token's principal name, which is the user ID, so it always equals the "sub" of the ID token,
 * as OIDC requires, and it never changes when the user changes email or username.
 * Roles are deliberately not returned: they are an internal concern, not identity data for third parties.
 */
@Component
public class UserInfoMapper implements Function<OidcUserInfoAuthenticationContext, OidcUserInfo> {
    private final AuthRepository authRepository;

    public UserInfoMapper(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    @Override
    public OidcUserInfo apply(OidcUserInfoAuthenticationContext context) {
        OAuth2Authorization authorization = context.getAuthorization();
        Set<String> scopes = context.getAccessToken().getScopes();
        String subject = authorization.getPrincipalName();

        // If the account no longer exists (or the subject is not a user ID), the token is useless.
        User user;
        try {
            user = authRepository.findById(Long.parseLong(subject)).orElseThrow(UserInfoMapper::invalidToken);
        } catch (NumberFormatException e) {
            throw invalidToken();
        }

        OidcUserInfo.Builder claims = OidcUserInfo.builder().subject(subject);
        if (scopes.contains(OidcScopes.PROFILE)) {
            claims.preferredUsername(user.getUsername());
        }
        if (scopes.contains(OidcScopes.EMAIL)) {
            claims.email(user.getEmail());
            claims.emailVerified(false); // you do not verify email addresses yet, so do not claim they are
        }
        return claims.build();
    }

    private static OAuth2AuthenticationException invalidToken() {
        return new OAuth2AuthenticationException(new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN));
    }
}
