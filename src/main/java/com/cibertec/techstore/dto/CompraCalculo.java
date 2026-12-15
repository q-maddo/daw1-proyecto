package com.cibertec.techstore.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompraCalculo {

    private List<LineaCompra> lineas;
    private BigDecimal subtotal;
    private BigDecimal igv;
    private BigDecimal total;
}