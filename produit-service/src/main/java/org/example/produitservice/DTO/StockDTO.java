package org.example.produitservice.DTO;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor


public class StockDTO {
    private Long produitId;
    private Integer quantiteDisponible;
    private String statut;
}