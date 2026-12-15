package com.cibertec.techstore.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.*;

// Una fila del "Historial de cambios de precio" del formulario de producto
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HistorialPrecioDTO {

    private LocalDateTime fecha;
    private String campo;              // PRECIO_VENTA o PRECIO_COMPRA
    private BigDecimal valorAnterior;  // sin IGV
    private BigDecimal valorNuevo;     // sin IGV
    private String usuario;            // quien hizo el cambio
}