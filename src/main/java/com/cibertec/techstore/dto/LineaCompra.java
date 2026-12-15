package com.cibertec.techstore.dto;

import java.math.BigDecimal;

import lombok.*;

// Una línea calculada: stock actual y nuevo, e importe
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LineaCompra {

    private Integer productoId;
    private String codigoSku;
    private String nombre;
    private Integer stock;           // antes de la compra
    private Integer stockNuevo;      // después de la compra
    private Integer stockMinimo;
    private Boolean sobreMinimo;     // true si el stock nuevo supera el mínimo
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal importe;
}