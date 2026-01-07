package org.example.gateawayservice;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    private SecretKey getSigningKey() {
        System.out.println("🔑 [JwtUtil] getSigningKey() appelé");
        System.out.println("   Secret configuré: " + (secret != null ? "OUI" : "NON"));
        System.out.println("   Longueur du secret: " + (secret != null ? secret.length() : 0) + " caractères");
        System.out.println("   Secret (premiers 30 chars): " + (secret != null ? secret.substring(0, Math.min(30, secret.length())) : "null") + "...");

        try {
            byte[] keyBytes = Base64.getDecoder().decode(secret);
            System.out.println("   ✅ Secret décodé en Base64, taille: " + keyBytes.length + " bytes");

            SecretKey key = Keys.hmacShaKeyFor(keyBytes);
            System.out.println("   ✅ Clé HMAC générée avec succès");

            return key;
        } catch (Exception e) {
            System.out.println("   ❌ ERREUR lors de la génération de la clé:");
            System.out.println("      Type: " + e.getClass().getName());
            System.out.println("      Message: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public Claims getAllClaimsFromToken(String token) {
        System.out.println("📋 [JwtUtil] getAllClaimsFromToken() appelé");
        System.out.println("   Token reçu (premiers 50 chars): " + token.substring(0, Math.min(50, token.length())) + "...");
        System.out.println("   Longueur du token: " + token.length() + " caractères");

        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            System.out.println("   ✅ Claims extraites avec succès:");
            System.out.println("      Subject (username): " + claims.getSubject());
            System.out.println("      Expiration: " + claims.getExpiration());
            System.out.println("      Issued At: " + claims.getIssuedAt());
            System.out.println("      Toutes les claims: " + claims);

            return claims;
        } catch (Exception e) {
            System.out.println("   ❌ ERREUR lors de l'extraction des claims:");
            System.out.println("      Type: " + e.getClass().getName());
            System.out.println("      Message: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public String getUsernameFromToken(String token) {
        System.out.println("👤 [JwtUtil] getUsernameFromToken() appelé");

        try {
            String username = getAllClaimsFromToken(token).getSubject();
            System.out.println("   ✅ Username extrait: " + username);
            return username;
        } catch (Exception e) {
            System.out.println("   ❌ ERREUR lors de l'extraction du username:");
            System.out.println("      Message: " + e.getMessage());
            throw e;
        }
    }

    public Date getExpirationDateFromToken(String token) {
        System.out.println("⏰ [JwtUtil] getExpirationDateFromToken() appelé");

        try {
            Date expiration = getAllClaimsFromToken(token).getExpiration();
            System.out.println("   ✅ Date d'expiration extraite: " + expiration);
            return expiration;
        } catch (Exception e) {
            System.out.println("   ❌ ERREUR lors de l'extraction de la date d'expiration:");
            System.out.println("      Message: " + e.getMessage());
            throw e;
        }
    }

    public boolean isTokenExpired(String token) {
        System.out.println("🕐 [JwtUtil] isTokenExpired() appelé");

        try {
            final Date expiration = getExpirationDateFromToken(token);
            Date now = new Date();
            boolean expired = expiration.before(now);

            System.out.println("   Date d'expiration: " + expiration);
            System.out.println("   Date actuelle: " + now);
            System.out.println("   Token expiré ? " + (expired ? "OUI ❌" : "NON ✅"));

            return expired;
        } catch (Exception e) {
            System.out.println("   ❌ ERREUR lors de la vérification d'expiration:");
            System.out.println("      Message: " + e.getMessage());
            throw e;
        }
    }

    public boolean validateToken(String token) {
        System.out.println("═══════════════════════════════════════════════");
        System.out.println("🔐 [JwtUtil] validateToken() DÉBUT");
        System.out.println("═══════════════════════════════════════════════");

        try {
            System.out.println("   Étape 1: Extraction des claims...");
            getAllClaimsFromToken(token);
            System.out.println("   ✅ Étape 1 réussie");

            System.out.println("   Étape 2: Vérification de l'expiration...");
            boolean notExpired = !isTokenExpired(token);
            System.out.println("   ✅ Étape 2 réussie");

            System.out.println("═══════════════════════════════════════════════");
            System.out.println("🎯 [JwtUtil] RÉSULTAT FINAL: " + (notExpired ? "TOKEN VALIDE ✅" : "TOKEN EXPIRÉ ❌"));
            System.out.println("═══════════════════════════════════════════════");

            return notExpired;

        } catch (Exception e) {
            System.out.println("═══════════════════════════════════════════════");
            System.out.println("❌ [JwtUtil] VALIDATION ÉCHOUÉE");
            System.out.println("   Type d'erreur: " + e.getClass().getName());
            System.out.println("   Message: " + e.getMessage());
            System.out.println("   Cause: " + e.getCause());
            e.printStackTrace();
            System.out.println("═══════════════════════════════════════════════");

            return false;
        }
    }
}