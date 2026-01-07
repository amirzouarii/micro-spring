package org.example.stockservice.mcp;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.stockservice.entity.MouvementStock;
import org.example.stockservice.entity.Stock;
import org.example.stockservice.service.StockService;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockTools {

    private final StockService stockService;

    @McpTool(
            name = "verifier_stock",
            description = "Vérifie si le stock est suffisant pour une quantité demandée"
    )
    public String verifierStock(Long produitId, Integer quantite) {
        log.info("MCP Tool: verifier_stock(produitId={}, quantite={})", produitId, quantite);

        Optional<Stock> stockOpt = stockService.findByProduitId(produitId);

        if (stockOpt.isEmpty()) {
            return String.format("❌ Aucun stock trouvé pour le produit ID %d", produitId);
        }

        Stock stock = stockOpt.get();
        boolean disponible = stock.getQuantiteDisponible() >= quantite;

        if (disponible) {
            return String.format(
                    "✅ Stock suffisant pour produit ID %d\n" +
                            "- Quantité disponible: %d unités\n" +
                            "- Quantité demandée: %d unités\n" +
                            "- Statut: %s",
                    produitId, stock.getQuantiteDisponible(), quantite, stock.getStatut()
            );
        } else {
            return String.format(
                    "❌ Stock insuffisant pour produit ID %d\n" +
                            "- Quantité disponible: %d unités\n" +
                            "- Quantité demandée: %d unités\n" +
                            "- Manquant: %d unités\n" +
                            "- Statut: %s",
                    produitId, stock.getQuantiteDisponible(), quantite,
                    quantite - stock.getQuantiteDisponible(), stock.getStatut()
            );
        }
    }

    @McpTool(
            name = "info_stock",
            description = "Obtient les informations détaillées du stock pour un produit"
    )
    public String infoStock(Long produitId) {
        log.info("MCP Tool: info_stock({})", produitId);

        Optional<Stock> stockOpt = stockService.findByProduitId(produitId);

        if (stockOpt.isEmpty()) {
            return String.format("❌ Aucun stock trouvé pour le produit ID %d", produitId);
        }

        Stock stock = stockOpt.get();

        return String.format(
                "📦 Stock produit ID %d:\n" +
                        "- Quantité disponible: %d unités\n" +
                        "- Statut: %s",
                produitId, stock.getQuantiteDisponible(), stock.getStatut()
        );
    }

    @McpTool(
            name = "ajouter_stock",
            description = "Ajoute des unités au stock d'un produit"
    )
    public String ajouterStock(Long produitId, Integer quantite) {
        log.info("MCP Tool: ajouter_stock(produitId={}, quantite={})", produitId, quantite);

        try {
            Stock stock = stockService.ajouterStock(produitId, quantite, "Ajout via MCP");

            return String.format(
                    "✅ Stock mis à jour pour produit ID %d\n" +
                            "- Quantité ajoutée: %d unités\n" +
                            "- Nouveau stock: %d unités\n" +
                            "- Nouveau statut: %s",
                    produitId, quantite, stock.getQuantiteDisponible(), stock.getStatut()
            );
        } catch (Exception e) {
            log.error("Erreur lors de l'ajout de stock", e);
            return String.format("❌ Erreur lors de l'ajout de stock: %s", e.getMessage());
        }
    }

    @McpTool(
            name = "retirer_stock",
            description = "Retire des unités du stock d'un produit (pour une vente par exemple)"
    )
    public String retirerStock(Long produitId, Integer quantite) {
        log.info("MCP Tool: retirer_stock(produitId={}, quantite={})", produitId, quantite);

        try {
            Stock stock = stockService.retirerStock(produitId, quantite, "Retrait via MCP");

            return String.format(
                    "✅ Stock mis à jour pour produit ID %d\n" +
                            "- Quantité retirée: %d unités\n" +
                            "- Stock restant: %d unités\n" +
                            "- Nouveau statut: %s",
                    produitId, quantite, stock.getQuantiteDisponible(), stock.getStatut()
            );
        } catch (Exception e) {
            log.error("Erreur lors du retrait de stock", e);
            return String.format("❌ Erreur: %s", e.getMessage());
        }
    }

    @McpTool(
            name = "lister_tous_stocks",
            description = "Liste tous les stocks disponibles"
    )
    public String listerTousStocks() {
        log.info("MCP Tool: lister_tous_stocks");

        List<Stock> stocks = stockService.findAll();

        if (stocks.isEmpty()) {
            return "Aucun stock enregistré";
        }

        return "📦 Tous les stocks:\n" +
                stocks.stream()
                        .map(s -> String.format(
                                "- Produit ID %d: %d unités (%s)",
                                s.getProduitId(), s.getQuantiteDisponible(), s.getStatut()
                        ))
                        .collect(Collectors.joining("\n"));
    }

    @McpTool(
            name = "historique_mouvements",
            description = "Affiche l'historique des mouvements de stock (entrées/sorties)"
    )
    public String historiqueMouvements() {
        log.info("MCP Tool: historique_mouvements");

        List<MouvementStock> mouvements = stockService.getHistoriqueMouvements();

        if (mouvements.isEmpty()) {
            return "Aucun mouvement de stock enregistré";
        }

        return "📋 Historique des mouvements de stock:\n" +
                mouvements.stream()
                        .map(m -> String.format(
                                "- %s: Produit %d - %d unités (%s)",
                                m.getType(), m.getProduitId(), m.getQuantite(), m.getDateMouvement()
                        ))
                        .collect(Collectors.joining("\n"));
    }

    @McpTool(
            name = "stocks_faibles",
            description = "Liste les produits avec un stock bas (moins de 10 unités)"
    )
    public String stocksFaibles() {
        log.info("MCP Tool: stocks_faibles");

        List<Stock> stocks = stockService.findAll().stream()
                .filter(s -> s.getQuantiteDisponible() < 10)
                .collect(Collectors.toList());

        if (stocks.isEmpty()) {
            return "✅ Tous les stocks sont suffisants (≥10 unités)";
        }

        return "⚠️ Produits avec stock faible:\n" +
                stocks.stream()
                        .map(s -> String.format(
                                "- Produit ID %d: %d unités (%s)",
                                s.getProduitId(), s.getQuantiteDisponible(), s.getStatut()
                        ))
                        .collect(Collectors.joining("\n"));
    }
}