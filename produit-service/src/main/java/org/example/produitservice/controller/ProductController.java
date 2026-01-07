package org.example.produitservice.controller;

import lombok.RequiredArgsConstructor;
import org.example.produitservice.entity.Product;
import org.example.produitservice.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produit")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService produitService;

    @GetMapping
    public List<Product> getAllProduits() {
        return produitService.findAll();
    }

    @GetMapping("/{id}")
    public Product getProduitById(@PathVariable Long id) {
        return produitService.findById(id).orElse(null);
    }

    @GetMapping("/categorie/{categorie}")
    public List<Product> getProduitsByCategorie(@PathVariable String categorie) {
        return produitService.findByCategorie(categorie);
    }

    @PostMapping
    public Product createProduit(@RequestBody Product produit) {
        return produitService.save(produit);
    }

    @GetMapping("/health")
    public String health() {
        return "Service Produit OK - " + produitService.findAll().size() + " produits";
    }
}