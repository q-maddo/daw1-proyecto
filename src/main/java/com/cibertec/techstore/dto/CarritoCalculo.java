package com.cibertec.techstore.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarritoCalculo {

    private List<LineaCarrito> lineas;
    private BigDecimal subtotal;      // op. gravada: productos menos descuento, sin IGV
    private BigDecimal igv;           // 18% sobre la base ya descontada
    private BigDecimal total;
    private List<String> avisos;
    private BigDecimal bruto;         // productos antes del descuento, sin IGV
    private BigDecimal descuento;     // sin IGV
    private String codigoCupon;       // null si no hay cupón aplicado
    private String errorCupon;        // motivo si el cupón no se pudo aplicar
}