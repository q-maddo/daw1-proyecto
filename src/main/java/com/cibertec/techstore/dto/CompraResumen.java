package com.cibertec.techstore.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.*;

// Fila del historial. El orden de los campos coincide con la consulta de CompraRepository.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompraResumen {

    private Integer id;
    private String numeroComprobante;
    private String proveedor;
    private LocalDate fecha;
    private BigDecimal total;
}