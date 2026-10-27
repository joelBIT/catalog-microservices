package eu.joel_rollny.gateway_server.filters;

import eu.joel_rollny.gateway_server.token.InternalTokenIssuer;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthentication;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Set;

/**
 * STEP 3 of the phantom token pattern: swap the credentials on the way through.
 *
 * By the time this filter runs, Spring Security has already introspected the opaque token and put the
 * result in the security context. The filter replaces the client's Authorization header with a
 * short-lived JWT, so the opaque token never reaches an internal service.
 *
 *  Paths listed in gateway.opaque-passthrough-paths (default: /userinfo) are forwarded with the
 *  ORIGINAL opaque token. These are endpoints of the authorization server itself. It issued the token and
 *  is one of the few parties allowed to see it (draft-ietf-oauth-v2-1, section 1.4), and /userinfo needs the
 *  real token to find the authorization it belongs to. Never put a path of a resource service on this list.
 *
 * Requests with no introspected token are forwarded unchanged. Those are the public routes to
 * auth-service (registration and login), where an Authorization header belongs to auth-service,
 * for example the HTTP Basic client credentials sent to /oauth2/token. Protected routes can't
 * reach this point without a token, because the security chain answers 401 first.
 */
@Component
public class PhantomTokenFilter implements GlobalFilter, Ordered {
    private final InternalTokenIssuer tokenIssuer;
    private final Set<String> opaquePassthroughPaths;

    public PhantomTokenFilter(InternalTokenIssuer tokenIssuer, @Value("${gateway.opaque-passthrough-paths:/userinfo}") Set<String> opaquePassthroughPaths) {
        this.tokenIssuer = tokenIssuer;
        this.opaquePassthroughPaths = opaquePassthroughPaths;
    }

    @Override
    public @NonNull Mono<Void> filter(@NonNull ServerWebExchange exchange, GatewayFilterChain chain) {
        if (opaquePassthroughPaths.contains(exchange.getRequest().getPath().value())) {
            return chain.filter(exchange); // authorization server endpoint: keep the opaque token
        }

        return ReactiveSecurityContextHolder.getContext()
            .flatMap(context -> Mono.justOrEmpty(context.getAuthentication()))
            .filter(BearerTokenAuthentication.class::isInstance)
            .cast(BearerTokenAuthentication.class)
            .map(tokenIssuer::issueFor)
            .map(jwt -> withBearer(exchange, jwt))
            // No introspected token: a public route to auth-service. Leave the request as it is.
            .defaultIfEmpty(exchange)
            .flatMap(chain::filter);
    }

    private static ServerWebExchange withBearer(ServerWebExchange exchange, String jwt) {
        ServerHttpRequest request = exchange.getRequest().mutate()
            .headers(headers -> headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + jwt))
            .build();
        return exchange.mutate().request(request).build();
    }

    /**
     * Must run before the filter that actually sends the request downstream. Order -1 means before the routing filter.
     */
    @Override
    public int getOrder() {
        return -1;
    }
}