package org.example.stockservice.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.stockservice.DTO.StockInfoDto;
import org.example.stockservice.entity.Stock;
import org.example.stockservice.service.StockService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
@Slf4j

public class StockController {

    private final StockService stockService;

    /**
     * Endpoint appelé par OpenFeign depuis Service Produit
     * Vérifie si le stock est suffisant pour une quantité donnée
     */
    @GetMapping("/verifier/{produitId}")
    public Boolean verifierDisponibilite(
            @PathVariable Long produitId,
            @RequestParam Integer quantite) {
        log.info("OpenFeign call: verifierDisponibilite(produitId={}, quantite={})", produitId, quantite);
        return stockService.verifierDisponibilite(produitId, quantite);
    }

    /**
     * Endpoint appelé par OpenFeign depuis Service Produit
     * Retourne les informations détaillées du stock
     */
    @GetMapping("/info/{produitId}")
    public StockInfoDto getStockInfo(@PathVariable Long produitId) {
        log.info("OpenFeign call: getStockInfo(produitId={})", produitId);

        Stock stock = stockService.findByProduitId(produitId)
                .orElseThrow(() -> new RuntimeException("Stock non trouvé pour produit " + produitId));

        return new StockInfoDto(
                stock.getProduitId(),
                stock.getQuantiteDisponible(),
                stock.getStatut()
        );
    }

    /**
     * Endpoint REST classique pour lister tous les stocks
     */
    @GetMapping
    public List<Stock> getAllStocks() {
        return stockService.findAll();
    }

    /**
     * Health check
     */
    @GetMapping("/health")
    public String health() {
        long count = stockService.findAll().size();
        return "Service Stock OK - " + count + " stocks enregistrés";
    }
}