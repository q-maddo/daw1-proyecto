package com.cibertec.techstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

// Cada cambio de precio de compra o de venta deja una fila aquí
@Entity
@Table(name = "historial_precio")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HistorialPrecio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    // PRECIO_VENTA o PRECIO_COMPRA
    @Column(name = "campo", length = 20, nullable = false)
    private String campo;

    @Column(name = "valor_anterior", nullable = false)
    private BigDecimal valorAnterior;

    @Column(name = "valor_nuevo", nullable = false)
    private BigDecimal valorNuevo;
}