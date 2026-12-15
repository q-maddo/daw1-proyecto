package com.cibertec.techstore.dto;

import java.math.BigDecimal;

import lombok.*;

// Una línea de la compra. Si no se envía el costo, se usa el precio de compra del producto.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompraItem {

    private Integer productoId;
    private Integer cantidad;
    private BigDecimal precioUnitario;   // costo sin IGV
}