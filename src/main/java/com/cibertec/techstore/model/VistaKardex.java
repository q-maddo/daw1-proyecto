package com.cibertec.techstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.*;
import lombok.*;

/** Mapea la vista vista_kardex (solo lectura, no se inserta ni se modifica). */
@Entity
@Immutable
@Table(name = "vista_kardex")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VistaKardex {

    @Id
    private Integer id;

    @Column(name = "fecha")
    private LocalDateTime fecha;

    @Column(name = "id_producto")
    private Integer idProducto;

    @Column(name = "codigo_sku")
    private String codigoSku;

    @Column(name = "producto")
    private String producto;

    @Column(name = "categoria")
    private String categoria;

    @Column(name = "stock_minimo")
    private Integer stockMinimo;

    @Column(name = "tipo_movimiento")
    private String tipoMovimiento;

    @Column(name = "origen")
    private String origen;

    @Column(name = "documento_ref")
    private String documentoRef;

    @Column(name = "cantidad")
    private Integer cantidad;

    @Column(name = "stock_anterior")
    private Integer stockAnterior;

    @Column(name = "stock_actual")
    private Integer stockActual;

    // Proveedor (si fue compra) o cliente (si fue venta)
    @Column(name = "parte")
    private String parte;

    // Costo unitario (compra) o precio de venta unitario (venta), sin IGV
    @Column(name = "precio_unitario")
    private BigDecimal precioUnitario;

    @Column(name = "usuario_responsable")
    private String usuarioResponsable;

    @Column(name = "id_compra")
    private Integer idCompra;

    @Column(name = "id_venta")
    private Integer idVenta;
}