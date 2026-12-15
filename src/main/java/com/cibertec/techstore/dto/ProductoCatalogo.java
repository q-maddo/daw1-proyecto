package com.cibertec.techstore.dto;

import java.math.BigDecimal;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductoCatalogo {

    private Integer id;
    private String codigoSku;
    private String nombre;
    private String marca;
    private Integer categoriaId;
    private String categoria;
    private String tipo;            // FISICO o SOFTWARE
    private String descripcion;
    private String imagenUrl;
    private BigDecimal precioVenta;     // sin IGV (solo referencia)
    private BigDecimal precioConIgv;    // el que se muestra: "Incluye IGV (18%)"
    private Integer stock;
    private String estadoStock;         // AGOTADO, POCO o DISPONIBLE
}