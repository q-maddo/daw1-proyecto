package com.cibertec.techstore.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

/** Mapea la tabla kardex. Ventas y compras insertarán aquí cada movimiento. */
@Entity
@Table(name = "kardex")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Kardex {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "id_tipo_movimiento", nullable = false)
    private TipoMovimiento tipoMovimiento;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "origen", length = 50, nullable = false)
    private String origen;

    @Column(name = "documento_ref", length = 50)
    private String documentoRef;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    @Column(name = "stock_anterior", nullable = false)
    private Integer stockAnterior;

    @Column(name = "stock_actual", nullable = false)
    private Integer stockActual;

    // Se guardan como id simple; cuando existan Compra y Venta se pueden pasar a @ManyToOne
    @Column(name = "id_compra")
    private Integer idCompra;

    @Column(name = "id_venta")
    private Integer idVenta;
}
