package org.example.produitservice.DTO;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "stock-service")
public interface StockClient {

    @GetMapping("/api/stock/verifier/{produitId}")
    Boolean verifierDisponibilite(@PathVariable Long produitId, @RequestParam Integer quantite);

    @GetMapping("/api/stock/info/{produitId}")
    StockDTO getStockInfo(@PathVariable Long produitId);
}