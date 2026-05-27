package com.food.gateway.security;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter implements GlobalFilter {

    private final JwtService jwtService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange,
                             GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        String method = request.getMethod().name();

        if ("OPTIONS".equals(method)) {
            return chain.filter(exchange);
        }

        if (path.contains("/api/users/login") ||
            path.contains("/api/users/register")) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);

        try {

            Claims claims = jwtService.extractAllClaims(token);
            String role = claims.get("role", String.class);
            String email = claims.getSubject();
            Object userIdClaim = claims.get("userId");

            // Forward authenticated user identity to downstream services
            HttpHeaders forwardedHeaders = new HttpHeaders();
            forwardedHeaders.putAll(request.getHeaders());
            forwardedHeaders.set("X-User-Email", email);
            forwardedHeaders.set("X-User-Role", role);
            if (userIdClaim != null) {
                forwardedHeaders.set("X-User-Id", String.valueOf(userIdClaim));
            }

            ServerHttpRequest mutatedRequest = new ServerHttpRequestDecorator(request) {
                @Override
                public HttpHeaders getHeaders() {
                    return forwardedHeaders;
                }
            };

            // Admin-only endpoints in user service
            if (method.equals("GET") &&
                (path.equals("/api/users/all") || path.startsWith("/api/users/internal/id")) &&
                !role.equals("ADMIN")) {

                exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                return exchange.getResponse().setComplete();
            }

            if (path.startsWith("/api/restaurants") &&
                method.equals("POST") &&
                !role.equals("ADMIN")) {

                exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                return exchange.getResponse().setComplete();
            }
            if (path.startsWith("/api/orders/place") &&
                    !role.equals("USER")) {

                    exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                    return exchange.getResponse().setComplete();
            }
         // Only ADMIN can update order status
            if (path.matches("/api/orders/\\d+/status") &&
                method.equals("PUT") &&
                !role.equals("ADMIN")) {

                exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                return exchange.getResponse().setComplete();
            }

            return chain.filter(exchange.mutate().request(mutatedRequest).build());

        } catch (Exception e) {
            log.warn("JWT validation failed for path {}", path, e);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }
}
