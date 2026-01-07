package org.example.gateawayservice;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public CorsWebFilter corsWebFilter() {
        System.out.println("═══════════════════════════════════════════════");
        System.out.println("🌐 [CorsConfig] Configuration CORS");
        System.out.println("═══════════════════════════════════════════════");

        CorsConfiguration corsConfig = new CorsConfiguration();

        // Origine autorisée (Angular)
        corsConfig.setAllowedOrigins(List.of("http://localhost:4200"));
        System.out.println("   ✅ Origine autorisée: http://localhost:4200");

        // Méthodes HTTP autorisées
        corsConfig.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        System.out.println("   ✅ Méthodes: GET, POST, PUT, DELETE, OPTIONS, PATCH");

        // Headers autorisés
        corsConfig.setAllowedHeaders(List.of("*"));
        System.out.println("   ✅ Headers: Tous autorisés");

        // Permettre l'envoi de credentials (cookies, Authorization header)
        corsConfig.setAllowCredentials(true);
        System.out.println("   ✅ Credentials: Autorisés");

        // Durée de cache pour la requête preflight
        corsConfig.setMaxAge(3600L);
        System.out.println("   ✅ Max Age: 3600s");

        // Headers exposés au client
        corsConfig.setExposedHeaders(List.of("Authorization"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);

        System.out.println("═══════════════════════════════════════════════");

        return new CorsWebFilter(source);
    }
}