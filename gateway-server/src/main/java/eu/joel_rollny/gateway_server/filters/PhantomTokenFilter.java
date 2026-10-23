package eu.joel_rollny.gateway_server.filters;

import eu.joel_rollny.gateway_server.token.InternalTokenIssuer;
import org.jspecify.annotations.NonNull;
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

/**
 * STEP 3 of the phantom token pattern: swap the credentials on the way through.
 *
 * By the time this filter runs, Spring Security has already introspected the opaque token and put the
 * result in the security context. The filter replaces the client's Authorization header with a
 * short-lived JWT, so the opaque token never reaches an internal service.
 *
 * Requests with no introspected token are forwarded unchanged. Those are the public routes to
 * auth-service (registration and login), where an Authorization header belongs to auth-service,
 * for example the HTTP Basic client credentials sent to /oauth2/token. Protected routes can't
 * reach this point without a token, because the security chain answers 401 first.
 */
@Component
public class PhantomTokenFilter implements GlobalFilter, Ordered {
    private final InternalTokenIssuer tokenIssuer;

    public PhantomTokenFilter(InternalTokenIssuer tokenIssuer) {
        this.tokenIssuer = tokenIssuer;
    }

    @Override
    public @NonNull Mono<Void> filter(@NonNull ServerWebExchange exchange, GatewayFilterChain chain) {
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