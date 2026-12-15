package com.cibertec.techstore.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.*;

// Resultado de POST /api/pedidos/calcular: líneas, totales y avisos para mostrar al cliente
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarritoCalculo {

    private List<LineaCarrito> lineas;
    private BigDecimal subtotal;
    private BigDecimal igv;
    private BigDecimal total;
    private List<String> avisos;
}