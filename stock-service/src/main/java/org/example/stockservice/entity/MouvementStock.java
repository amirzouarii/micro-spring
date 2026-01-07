package org.example.stockservice.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "mouvements_stock")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MouvementStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long produitId;

    @Column(nullable = false)
    private String type; // ENTREE, SORTIE

    @Column(nullable = false)
    private Integer quantite;

    private String description;

    @Column(nullable = false)
    private LocalDateTime dateMouvement;

    @PrePersist
    public void prePersist() {
        dateMouvement = LocalDateTime.now();
    }
}