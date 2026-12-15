package com.cibertec.techstore.dto;

import java.math.BigDecimal;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemBorrador {

    private Integer productoId;
    private String codigoSku;
    private String nombre;
    private Integer cantidad;
    private BigDecimal precioUnitario;
}