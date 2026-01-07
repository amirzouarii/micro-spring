package org.example.stockservice.service;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.stockservice.entity.MouvementStock;
import org.example.stockservice.entity.Stock;
import org.example.stockservice.repository.MouvementStockRepository;
import org.example.stockservice.repository.StockRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
@Slf4j
public class StockService {

    private final StockRepository stockRepository;
    private final MouvementStockRepository mouvementRepository;

    public Optional<Stock> findByProduitId(Long produitId) {
        return stockRepository.findByProduitId(produitId);
    }

    public List<Stock> findAll() {
        return stockRepository.findAll();
    }

    public boolean verifierDisponibilite(Long produitId, Integer quantite) {
        Optional<Stock> stockOpt = stockRepository.findByProduitId(produitId);
        return stockOpt.map(stock -> stock.getQuantiteDisponible() >= quantite).orElse(false);
    }

    @Transactional
    public Stock ajouterStock(Long produitId, Integer quantite, String description) {
        Stock stock = stockRepository.findByProduitId(produitId)
                .orElseGet(() -> {
                    Stock newStock = new Stock();
                    newStock.setProduitId(produitId);
                    newStock.setQuantiteDisponible(0);
                    newStock.setStatut("RUPTURE");
                    return newStock;
                });

        stock.setQuantiteDisponible(stock.getQuantiteDisponible() + quantite);
        stock.updateStatut();

        // Enregistrer le mouvement
        MouvementStock mouvement = new MouvementStock();
        mouvement.setProduitId(produitId);
        mouvement.setType("ENTREE");
        mouvement.setQuantite(quantite);
        mouvement.setDescription(description);
        mouvementRepository.save(mouvement);

        return stockRepository.save(stock);
    }

    @Transactional
    public Stock retirerStock(Long produitId, Integer quantite, String description) {
        Stock stock = stockRepository.findByProduitId(produitId)
                .orElseThrow(() -> new RuntimeException("Stock non trouvé pour produit " + produitId));

        if (stock.getQuantiteDisponible() < quantite) {
            throw new RuntimeException("Stock insuffisant");
        }

        stock.setQuantiteDisponible(stock.getQuantiteDisponible() - quantite);
        stock.updateStatut();

        // Enregistrer le mouvement
        MouvementStock mouvement = new MouvementStock();
        mouvement.setProduitId(produitId);
        mouvement.setType("SORTIE");
        mouvement.setQuantite(quantite);
        mouvement.setDescription(description);
        mouvementRepository.save(mouvement);

        return stockRepository.save(stock);
    }

    public List<MouvementStock> getHistoriqueMouvements() {
        return mouvementRepository.findTop20ByOrderByDateMouvementDesc();
    }

    public List<MouvementStock> getHistoriqueProduit(Long produitId) {
        return mouvementRepository.findByProduitIdOrderByDateMouvementDesc(produitId);
    }
}