package com.skillsync.gateway.security;

import io.jsonwebtoken.Claims;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;


@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/auth/register",
            "/api/auth/login",
            
            // Centralized Swagger
            "/swagger-ui",
            "/swagger-ui.html",
            "/v3/api-docs",
            "/docs/",

            // Other public endpoints
            "/webjars",
            "/eureka"
    );

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        if (isPublic(path)) {
            return chain.filter(exchange);
        }

        ServerHttpRequest request = exchange.getRequest();
        String authHeader = request.getHeaders().getFirst("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return unauthorized(exchange);
        }

        String token = authHeader.substring(7);

        if (!jwtUtil.isValid(token)) {
            return unauthorized(exchange);
        }

        Claims claims = jwtUtil.parseClaims(token);
        Object userIdClaim = claims.get("userId");
        Object emailClaim = claims.get("email");
        Object roleClaim = claims.get("role");

        if (userIdClaim == null || emailClaim == null || roleClaim == null) {
            return unauthorized(exchange);
        }

        String userId = String.valueOf(userIdClaim);
        String email = String.valueOf(emailClaim);
        String role = String.valueOf(roleClaim);

        ServerHttpRequest mutatedRequest = request.mutate()
                .headers(headers -> {
                	//to remove the already if any headers are there 
                    headers.remove("X-Auth-User-Id");
                    headers.remove("X-Auth-User-Email");
                    headers.remove("X-Auth-User-Role");
                })
                .header("X-Auth-User-Id", userId)
                .header("X-Auth-User-Email", email)
                .header("X-Auth-User-Role", role)
                .build();

        ServerWebExchange mutatedExchange = exchange.mutate().request(mutatedRequest).build();

        return chain.filter(mutatedExchange);
    }

    private boolean isPublic(String path) {
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        return response.setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
