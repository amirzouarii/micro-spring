package org.example.gateawayservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {


        return builder.routes()
                // Route AUTH SERVICE - PAS de filtre JWT (pour la connexion)
                .route("auth-server", r -> {

                    System.out.println("   JWT Filter: NON (route publique)");
                    return r.path("/api/auth/**")
                            .filters(f -> f.stripPrefix(0))
                            .uri("lb://AUTH-SERVER");
                })

                .route("agent-service", r -> {
                    System.out.println("📍 Route: agent-service → /api/agent/** (PROTÉGÉ)");
                    return r.path("/api/agent/**")
                            .filters(f -> f.filter(jwtAuthenticationFilter))  // ← AJOUTÉ
                            .uri("lb://AGENT-SERVICE");
                })


                // Route SERVICE METIER 1 - AVEC filtre JWT
                .route("produit-service", r -> {

                    return r.path("/api/produits/**")
                            .filters(f -> {
                                System.out.println("   🔐 Ajout du JWT Filter pour /api/produits/**");
                                return f.stripPrefix(0)
                                        .filter(jwtAuthenticationFilter);
                            })
                            .uri("lb://PRODUIT-SERVICE");
                })

                // Route SERVICE METIER 2 - AVEC filtre JWT
                .route("stock-service", r -> {
                    System.out.println("📍 Route configurée: stock-service");
                    System.out.println("   Path: /api/stock/**");
                    System.out.println("   URI: lb://STOCK-SERVICE");
                    System.out.println("   JWT Filter: OUI ✅");
                    return r.path("/api/stock/**")
                            .filters(f -> {
                                System.out.println("   🔐 Ajout du JWT Filter pour /api/stock/**");
                                return f.stripPrefix(0)
                                        .filter(jwtAuthenticationFilter);
                            })
                            .uri("lb://STOCK-SERVICE");
                })

                .build();
    }
}