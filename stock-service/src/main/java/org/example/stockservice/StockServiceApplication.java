package org.example.stockservice;

import org.example.stockservice.entity.Stock;
import org.example.stockservice.repository.StockRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient

public class StockServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(StockServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner initDatabase(StockRepository stockRepository) {
        return args -> {
            if (stockRepository.count() == 0) {
                stockRepository.save(new Stock(null, 1L, 50, "EN_STOCK"));  // Laptop Dell XPS
                stockRepository.save(new Stock(null, 2L, 30, "EN_STOCK"));  // iPhone 15 Pro
                stockRepository.save(new Stock(null, 3L, 15, "EN_STOCK"));  // Samsung Galaxy S24
                stockRepository.save(new Stock(null, 4L, 25, "EN_STOCK"));  // MacBook Air M2
                stockRepository.save(new Stock(null, 5L, 100, "EN_STOCK")); // Sony WH-1000XM5
                System.out.println("✅ 5 stocks initialisés dans la base de données");
            }
        };

    }

}
