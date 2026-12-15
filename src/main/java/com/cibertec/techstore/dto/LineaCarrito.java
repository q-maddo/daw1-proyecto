package com.cibertec.techstore.dto;

import java.math.BigDecimal;

import lombok.*;

// Una línea del carrito ya calculada por la API
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LineaCarrito {

    private Integer productoId;
    private String codigoSku;
    private String nombre;
    private String categoria;
    private String imagenUrl;
    private Integer stock;
    private String estadoStock;
    private Integer cantidad;          // puede venir ajustada al stock disponible
    private BigDecimal precioUnitario; // sin IGV
    private BigDecimal subtotal;
}