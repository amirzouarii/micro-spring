package org.example.gateawayservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GatewayFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        System.out.println("==========================================");
        System.out.println("🔍 JWT FILTER - Début");
        System.out.println("📍 Path: " + request.getPath());
        System.out.println("📍 Method: " + request.getMethod());
        System.out.println("📍 Headers complets: " + request.getHeaders());
        System.out.println("==========================================");

        // Récupérer le header Authorization
        String authHeader = request.getHeaders().getFirst("Authorization");

        System.out.println("🔑 Authorization Header: " + authHeader);

        // Vérifier si le header existe
        if (authHeader == null) {
            System.out.println("❌ ERREUR: Authorization header manquant");
            return onError(exchange, "Missing authorization header", HttpStatus.UNAUTHORIZED);
        }

        // Vérifier le format du header
        if (!authHeader.startsWith("Bearer ")) {
            System.out.println("❌ ERREUR: Authorization header ne commence pas par 'Bearer '");
            System.out.println("   Valeur reçue: " + authHeader);
            return onError(exchange, "Invalid authorization header", HttpStatus.UNAUTHORIZED);
        }

        String token = authHeader.substring(7);
        System.out.println("🎫 Token extrait (premiers 50 caractères): " + token.substring(0, Math.min(50, token.length())) + "...");

        // Valider le token
        try {
            System.out.println("🔐 Validation du token en cours...");

            boolean isValid = jwtUtil.validateToken(token);
            System.out.println("✅ Token valide ? " + isValid);

            if (!isValid) {
                System.out.println("❌ ERREUR: Token invalide ou expiré");
                return onError(exchange, "Invalid or expired token", HttpStatus.UNAUTHORIZED);
            }

            // Ajouter les informations utilisateur dans les headers
            String username = jwtUtil.getUsernameFromToken(token);
            System.out.println("👤 Username extrait: " + username);

            ServerHttpRequest modifiedRequest = request.mutate()
                    .header("X-User-Username", username)
                    .build();

            System.out.println("✅ JWT FILTER - Succès, transmission au service");
            System.out.println("==========================================");

            return chain.filter(exchange.mutate().request(modifiedRequest).build());

        } catch (Exception e) {
            System.out.println("❌ EXCEPTION lors de la validation du token:");
            System.out.println("   Type: " + e.getClass().getName());
            System.out.println("   Message: " + e.getMessage());
            e.printStackTrace();
            System.out.println("==========================================");
            return onError(exchange, "Token validation failed: " + e.getMessage(), HttpStatus.UNAUTHORIZED);
        }
    }

    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        System.out.println("🚨 Envoi de la réponse d'erreur: " + message);

        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().add("Content-Type", "application/json");

        String errorResponse = String.format(
                "{\"error\": \"%s\", \"message\": \"%s\", \"status\": %d}",
                status.getReasonPhrase(),
                message,
                status.value()
        );

        System.out.println("📤 Réponse JSON: " + errorResponse);
        System.out.println("==========================================");

        return response.writeWith(
                Mono.just(response.bufferFactory().wrap(errorResponse.getBytes()))
        );
    }
}