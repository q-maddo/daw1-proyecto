package com.cibertec.techstore.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.*;

@Getter @Setter @NoArgsConstructor
public class CuponRequest {
    private String codigo;
    private String tipo;            // PORCENTAJE o MONTO
    private BigDecimal valor;
    private BigDecimal montoMinimo; // sin IGV
    private String alcance;         // TODO, CATEGORIA o PRODUCTO
    private Integer categoriaId;
    private Integer productoId;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Integer horaInicio;     // 0 a 23 (vacío = 0)
    private Integer horaFin;        // 1 a 24 (vacío = 24)
    private String diasSemana;      // "1,2,3,4,5" (vacío = todos)
    private Integer usosMax;
}