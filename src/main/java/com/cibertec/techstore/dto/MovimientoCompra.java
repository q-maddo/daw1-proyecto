package com.cibertec.techstore.dto;

import lombok.*;

// Lo que el Kardex guardó por cada producto (modal "Compra registrada")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoCompra {

    private String producto;
    private Integer cantidad;
    private Integer stockAnterior;
    private Integer stockNuevo;
}