package org.example.stockservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor


public class Stock {


@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;



@Column(nullable = false, unique = true)
private Long produitId;

@Column(nullable = false)
private Integer quantiteDisponible;

@Column(nullable = false)
private String statut; // EN_STOCK, STOCK_BAS, RUPTURE

/**
 * Met à jour automatiquement le statut selon la quantité
 */
public void updateStatut() {
    if (quantiteDisponible == 0) {
        this.statut = "RUPTURE";
    } else if (quantiteDisponible < 10) {
        this.statut = "STOCK_BAS";
    } else {
        this.statut = "EN_STOCK";
    }
}
}
