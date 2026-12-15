package com.cibertec.techstore.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.*;

@Getter @Setter @NoArgsConstructor
public class CuponDTO {
    private Integer id;
    private String codigo;
    private String tipo;
    private BigDecimal valor;
    private BigDecimal montoMinimo;
    private String alcance;
    private Integer categoriaId;
    private String categoria;
    private Integer productoId;
    private String producto;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Integer horaInicio;
    private Integer horaFin;
    private String diasSemana;
    private Integer usosMax;
    private Long usos;
    private Boolean activo;
    private String estado;                 // ACTIVO, DESACTIVADO, PROGRAMADO, VENCIDO o AGOTADO
    private BigDecimal descuentoOtorgado;  // sin IGV
    private BigDecimal ventasBase;         // ventas (sin IGV) que usaron el cupón, antes del descuento
    private Integer margen;                // % de margen tras el descuento (null si aún no se usó)
}