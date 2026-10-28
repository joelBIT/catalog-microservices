package eu.joel_rollny.auth_service.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DefaultOAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.core.OAuth2TokenIntrospectionClaimNames;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.resource.introspection.BadOpaqueTokenException;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lets auth-service's own protected endpoints (/userinfo) accept the opaque access tokens it issues.
 *
 * It looks the token up directly in the OAuth2AuthorizationService (the same JDBC table the
 * /oauth2/introspect endpoint uses), so there is no HTTP call to itself. A token that is unknown,
 * expired or revoked (for example deleted by UserTokenRevoker) is rejected.
 */
@Component
public class AuthorizationServerOpaqueTokenIntrospector implements OpaqueTokenIntrospector {
    private final OAuth2AuthorizationService authorizationService;

    public AuthorizationServerOpaqueTokenIntrospector(OAuth2AuthorizationService authorizationService) {
        this.authorizationService = authorizationService;
    }

    @Override
    public OAuth2AuthenticatedPrincipal introspect(String token) {
        OAuth2Authorization authorization = authorizationService.findByToken(token, OAuth2TokenType.ACCESS_TOKEN);
        if (authorization == null) {
            throw new BadOpaqueTokenException("Unknown token");
        }

        OAuth2Authorization.Token<OAuth2AccessToken> accessToken = authorization.getToken(OAuth2AccessToken.class);
        if (accessToken == null || !accessToken.isActive()) {
            throw new BadOpaqueTokenException("Inactive token");
        }

        OAuth2AccessToken value = accessToken.getToken();

        Map<String, Object> attributes = new HashMap<>();
        if (accessToken.getClaims() != null) {
            attributes.putAll(accessToken.getClaims()); // includes the "roles" claim from the token customizer
        }
        attributes.put(OAuth2TokenIntrospectionClaimNames.ACTIVE, true);
        attributes.put(OAuth2TokenIntrospectionClaimNames.SUB, authorization.getPrincipalName());
        attributes.put(OAuth2TokenIntrospectionClaimNames.CLIENT_ID, authorization.getRegisteredClientId());
        // Spring builds the OAuth2AccessToken for the authentication from these two, as Instants.
        if (value.getIssuedAt() != null) {
            attributes.put(OAuth2TokenIntrospectionClaimNames.IAT, value.getIssuedAt());
        }
        if (value.getExpiresAt() != null) {
            attributes.put(OAuth2TokenIntrospectionClaimNames.EXP, value.getExpiresAt());
        }

        List<GrantedAuthority> authorities = new ArrayList<>();
        for (String scope : value.getScopes()) {
            authorities.add(new SimpleGrantedAuthority("SCOPE_" + scope));
        }

        return new DefaultOAuth2AuthenticatedPrincipal(authorization.getPrincipalName(), attributes, authorities);
    }
}
