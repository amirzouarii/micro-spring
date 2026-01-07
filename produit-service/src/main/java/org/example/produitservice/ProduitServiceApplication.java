package org.example.produitservice;

import org.example.produitservice.entity.Product;
import org.example.produitservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableFeignClients
public class ProduitServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProduitServiceApplication.class, args);


    }

    @Bean
    CommandLineRunner initDatabase(ProductRepository produitRepository) {
        return args -> {
            if (produitRepository.count() == 0) {
                produitRepository.save(new Product(null, "Laptop Dell XPS", "Ordinateur portable haute performance", 1299.99, "ELECTRONIQUE"));
                produitRepository.save(new Product(null, "iPhone 15 Pro", "Smartphone Apple dernière génération", 1199.99, "ELECTRONIQUE"));
                produitRepository.save(new Product(null, "Samsung Galaxy S24", "Smartphone Samsung", 899.99, "ELECTRONIQUE"));
                produitRepository.save(new Product(null, "MacBook Air M2", "Ordinateur portable Apple", 1499.99, "ELECTRONIQUE"));
                produitRepository.save(new Product(null, "Sony WH-1000XM5", "Casque audio sans fil", 349.99, "AUDIO"));
                System.out.println("✅ 5 produits initialisés dans la base de données");
            }
        };


    }
    }
