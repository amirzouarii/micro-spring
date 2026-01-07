package org.example.stockservice.DTO;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor


public class StockInfoDto
{

    private Long produitId;
    private Integer quantiteDisponible;
    private String statut;
}

