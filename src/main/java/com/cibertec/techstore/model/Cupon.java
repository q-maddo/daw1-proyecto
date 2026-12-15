package com.cibertec.techstore.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cupones")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Cupon {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "codigo", length = 30, nullable = false, unique = true)
    private String codigo;
    @Column(name = "tipo", length = 12, nullable = false)      // PORCENTAJE o MONTO
    private String tipo;
    @Column(name = "valor", nullable = false)
    private BigDecimal valor;
    @Column(name = "monto_minimo", nullable = false)           // sin IGV
    private BigDecimal montoMinimo = BigDecimal.ZERO;
    @Column(name = "alcance", length = 10, nullable = false)   // TODO, CATEGORIA o PRODUCTO
    private String alcance = "TODO";
    @ManyToOne @JoinColumn(name = "id_categoria")
    private Categoria categoria;
    @ManyToOne @JoinColumn(name = "id_producto")
    private Producto producto;
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;
    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;
    @Column(name = "hora_inicio", nullable = false)
    private Integer horaInicio = 0;
    @Column(name = "hora_fin", nullable = false)
    private Integer horaFin = 24;
    @Column(name = "dias_semana", length = 13, nullable = false)  // 1 = lunes ... 7 = domingo
    private String diasSemana = "1,2,3,4,5,6,7";
    @Column(name = "usos_max", nullable = false)
    private Integer usosMax;
    @Column(name = "activo", nullable = false)
    private Boolean activo = true;
}