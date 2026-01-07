package org.example.produitservice.mcp;


import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.produitservice.DTO.StockClient;
import org.example.produitservice.DTO.StockDTO;
import org.example.produitservice.entity.Product;
import org.example.produitservice.service.ProductService;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProduitTools {

    private final ProductService produitService;
    private final StockClient stockClient;

    @McpTool(
            name = "rechercher_produit",
            description = "Recherche un produit par son nom dans le catalogue"
    )
    public String rechercherProduit(String nom) {
        log.info("MCP Tool: rechercher_produit({})", nom);

        Optional<Product> produit = produitService.findByNom(nom);

        if (produit.isEmpty()) {
            return String.format("Aucun produit trouvé avec le nom '%s'", nom);
        }

        Product p = produit.get();
        return String.format(
                "Produit trouvé:\n" +
                        "- ID: %d\n" +
                        "- Nom: %s\n" +
                        "- Description: %s\n" +
                        "- Prix: %.2f EUR\n" +
                        "- Catégorie: %s",
                p.getId(), p.getNom(), p.getDescription(), p.getPrix(), p.getCategorie()
        );
    }

    @McpTool(
            name = "lister_produits",
            description = "Liste tous les produits disponibles dans le catalogue"
    )
    public String listerProduits() {
        log.info("MCP Tool: lister_produits");

        List<Product> produits = produitService.findAll();

        if (produits.isEmpty()) {
            return "Aucun produit dans le catalogue";
        }

        return "Catalogue des produits:\n" +
                produits.stream()
                        .map(p -> String.format("- [ID:%d] %s - %.2f EUR (%s)",
                                p.getId(), p.getNom(), p.getPrix(), p.getCategorie()))
                        .collect(Collectors.joining("\n"));
    }

    @McpTool(
            name = "produits_par_categorie",
            description = "Liste les produits d'une catégorie spécifique (ELECTRONIQUE, AUDIO, etc.)"
    )
    public String produitsParCategorie(String categorie) {
        log.info("MCP Tool: produits_par_categorie({})", categorie);

        List<Product> produits = produitService.findByCategorie(categorie.toUpperCase());

        if (produits.isEmpty()) {
            return String.format("Aucun produit dans la catégorie '%s'", categorie);
        }

        return String.format("Produits de la catégorie %s:\n", categorie) +
                produits.stream()
                        .map(p -> String.format("- %s - %.2f EUR", p.getNom(), p.getPrix()))
                        .collect(Collectors.joining("\n"));
    }

    @McpTool(
            name = "ajouter_produit",
            description = "Ajoute un nouveau produit au catalogue"
    )
    public String ajouterProduit(String nom, String description, Double prix, String categorie) {
        log.info("MCP Tool: ajouter_produit({}, {}, {}, {})", nom, description, prix, categorie);

        Product produit = new Product();
        produit.setNom(nom);
        produit.setDescription(description);
        produit.setPrix(prix);
        produit.setCategorie(categorie.toUpperCase());

        Product saved = produitService.save(produit);

        return String.format(
                "✅ Produit ajouté avec succès:\n" +
                        "- ID: %d\n" +
                        "- Nom: %s\n" +
                        "- Prix: %.2f EUR",
                saved.getId(), saved.getNom(), saved.getPrix()
        );
    }

    /**
     * 🔥 OUTIL PRINCIPAL - Utilise OpenFeign + Circuit Breaker
     */
    @McpTool(
            name = "verifier_disponibilite_complete",
            description = "Vérifie si un produit existe ET si le stock est suffisant (utilise OpenFeign vers Service Stock)"
    )
    @CircuitBreaker(name = "stockService", fallbackMethod = "verifierDisponibiliteFallback")
    public String verifierDisponibiliteComplete(Long produitId, Integer quantite) {
        log.info("MCP Tool: verifier_disponibilite_complete(produitId={}, quantite={})", produitId, quantite);

        // 1. Vérifier que le produit existe dans notre catalogue
        Optional<Product> produitOpt = produitService.findById(produitId);

        if (produitOpt.isEmpty()) {
            return String.format("❌ Produit avec ID %d non trouvé dans le catalogue", produitId);
        }

        Product produit = produitOpt.get();

        // 2. Appeler Service Stock via OpenFeign
        log.info("🔗 Calling Service Stock via OpenFeign for produitId={}", produitId);
        Boolean stockDispo = stockClient.verifierDisponibilite(produitId, quantite);

        if (stockDispo) {
            return String.format(
                    "✅ Produit '%s' est disponible!\n" +
                            "- Prix: %.2f EUR\n" +
                            "- Quantité demandée: %d unités\n" +
                            "- Statut: EN STOCK",
                    produit.getNom(), produit.getPrix(), quantite
            );
        } else {
            return String.format(
                    "⚠️ Produit '%s' existe mais stock insuffisant\n" +
                            "- Quantité demandée: %d unités\n" +
                            "- Statut: RUPTURE DE STOCK",
                    produit.getNom(), quantite
            );
        }
    }

    /**
     * Méthode de fallback si Service Stock est indisponible
     */
    private String verifierDisponibiliteFallback(Long produitId, Integer quantite, Exception e) {
        log.error("⚠️ Circuit Breaker activé pour verifier_disponibilite_complete", e);

        Optional<Product> produitOpt = produitService.findById(produitId);

        if (produitOpt.isEmpty()) {
            return String.format("❌ Produit avec ID %d non trouvé", produitId);
        }

        Product produit = produitOpt.get();

        return String.format(
                "⚠️ Service de vérification de stock temporairement indisponible\n" +
                        "- Produit: %s (%.2f EUR)\n" +
                        "- Le produit existe dans notre catalogue\n" +
                        "- Impossible de vérifier le stock actuellement\n" +
                        "- Veuillez réessayer dans quelques instants",
                produit.getNom(), produit.getPrix()
        );
    }

    @McpTool(
            name = "info_stock_produit",
            description = "Obtient les informations détaillées du stock pour un produit (utilise OpenFeign)"
    )
    @CircuitBreaker(name = "stockService", fallbackMethod = "infoStockFallback")
    public String infoStockProduit(Long produitId) {
        log.info("MCP Tool: info_stock_produit({})", produitId);

        Optional<Product> produitOpt = produitService.findById(produitId);

        if (produitOpt.isEmpty()) {
            return String.format("❌ Produit avec ID %d non trouvé", produitId);
        }

        Product produit = produitOpt.get();

        // Appel OpenFeign
        log.info("🔗 Calling Service Stock via OpenFeign for stock info");



        StockDTO stockInfo = stockClient.getStockInfo(produitId);

        return String.format(
                "📦 Information stock pour '%s':\n" +
                        "- Quantité disponible: %d unités\n" +
                        "- Statut: %s\n" +
                        "- Prix unitaire: %.2f EUR",
                produit.getNom(),
                stockInfo.getQuantiteDisponible(),
                stockInfo.getStatut(),
                produit.getPrix()
        );
    }

    private String infoStockFallback(Long produitId, Exception e) {
        log.error("⚠️ Circuit Breaker activé pour info_stock_produit", e);
        return "⚠️ Service de stock temporairement indisponible. Impossible de récupérer les informations.";
    }
}