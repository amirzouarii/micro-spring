package org.example.produitservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.produitservice.entity.Product;
import org.example.produitservice.repository.ProductRepository;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository produitRepository;

    public List<Product> findAll() {
        return produitRepository.findAll();
    }

    public Optional<Product> findById(Long id) {
        return produitRepository.findById(id);
    }

    public Optional<Product> findByNom(String nom) {
        return produitRepository.findByNomContainingIgnoreCase(nom);
    }

    public List<Product> findByCategorie(String categorie) {
        return produitRepository.findByCategorie(categorie);
    }

    public Product save(Product produit) {
        return produitRepository.save(produit);
    }

    public void deleteById(Long id) {
        produitRepository.deleteById(id);
    }
}
