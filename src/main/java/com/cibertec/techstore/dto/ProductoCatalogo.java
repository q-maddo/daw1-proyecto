package com.cibertec.techstore.dto;

import java.math.BigDecimal;

import lombok.*;

// Lo que ve el público en la tienda. No incluye precio de compra, proveedor ni stock mínimo.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductoCatalogo {

    private Integer id;
    private String codigoSku;
    private String nombre;
    private Integer categoriaId;
    private String categoria;
    private String tipo;            // FISICO o SOFTWARE
    private String descripcion;
    private String imagenUrl;
    private BigDecimal precioVenta;     // sin IGV
    private BigDecimal precioConIgv;    // con IGV, para mostrar "+ 18% al pagar"
    private Integer stock;
    private String estadoStock;         // AGOTADO, POCO o DISPONIBLE
}