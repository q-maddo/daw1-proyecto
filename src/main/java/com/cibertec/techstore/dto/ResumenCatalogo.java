package com.cibertec.techstore.dto;

import java.math.BigDecimal;

import lombok.*;

// Totales de la tienda: productos visibles, unidades en stock y rango de precios
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResumenCatalogo {

    private Long totalProductos;
    private Long unidadesDisponibles;
    private BigDecimal precioMinimo;
    private BigDecimal precioMaximo;
}