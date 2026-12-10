package com.cibertec.techstore.dto;

import java.math.BigDecimal;

import lombok.*;

// Lo que ve el público en la tienda. No incluye precio de compra ni proveedor.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductoCatalogo {

    private Integer id;
    private String codigoSku;
    private String nombre;
    private String categoria;
    private String descripcion;
    private String imagenUrl;
    private BigDecimal precioVenta;
    private Integer stock;
}