package eu.joel_rollny.gateway_server.token;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthentication;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.*;

/**
 * STEP 2 of the phantom token pattern: turn the introspection result into a short-lived JWT.
 *
 * Only claims that internal services need are copied. The JWT is signed with the gateway's key
 * and expires after a minute or so, so it is not worth stealing and never leaves the internal network.
 */
@Component
public class InternalTokenIssuer {
    private final JwtEncoder encoder;
    private final String issuer;
    private final long ttlSeconds;

    public InternalTokenIssuer(JwtEncoder encoder,
                               @Value("${gateway.internal-issuer}") String issuer,
                               @Value("${gateway.internal-token-ttl-seconds}") long ttlSeconds) {
        this.encoder = encoder;
        this.issuer = issuer;
        this.ttlSeconds = ttlSeconds;
    }

    public String issueFor(BearerTokenAuthentication authentication) {
        OAuth2AuthenticatedPrincipal principal = (OAuth2AuthenticatedPrincipal) authentication.getPrincipal();
        Instant now = Instant.now();

        // Spring turned the introspected "scope" into SCOPE_xxx authorities; undo the prefix.
        Set<String> scopes = new TreeSet<>();
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String name = authority.getAuthority();
            if (Objects.nonNull(name) && name.startsWith("SCOPE_")) {
                scopes.add(name.substring("SCOPE_".length()));
            }
        }

        Set<String> roles = new TreeSet<>();
        Object rawRoles = principal.getAttribute("roles");
        if (rawRoles instanceof Collection<?> collection) {
            collection.forEach(role -> roles.add(String.valueOf(role)));
        }

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(principal.getName())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(ttlSeconds))
                .id(UUID.randomUUID().toString())
                .claim("scope", scopes)
                .claim("roles", roles);

        String clientId = principal.getAttribute("client_id");
        if (clientId != null) {
            claims.claim("client_id", clientId);
        }

        String username = principal.getAttribute("preferred_username");
        if (username != null) {
            claims.claim("preferred_username", username);
        }

        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
    }
}