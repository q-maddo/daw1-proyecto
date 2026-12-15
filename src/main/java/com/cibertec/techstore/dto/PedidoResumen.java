package com.cibertec.techstore.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.*;

// Fila de la lista de pedidos
@Getter
@Setter
@NoArgsConstructor
public class PedidoResumen {

    private Integer id;
    private String cliente;
    private LocalDateTime fecha;
    private Integer cantidadItems;     // suma de unidades
    private BigDecimal total;          // con IGV
    private String estadoPedido;
    private String metodoPago;
    private String imagenUrl;          // del primer producto
    private String codigoCupon;
}