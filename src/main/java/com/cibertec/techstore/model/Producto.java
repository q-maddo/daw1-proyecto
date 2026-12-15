package com.cibertec.techstore.model;

import java.math.BigDecimal;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    @ManyToOne
    @JoinColumn(name = "id_proveedor", nullable = false)
    private Proveedor proveedor;

    @Column(name = "codigo_sku", length = 50, nullable = false, unique = true)
    private String codigoSku;

    @Column(name = "nombre", length = 150, nullable = false)
    private String nombre;

    @Column(name = "marca", length = 50, nullable = false)
    private String marca;

    @Column(name = "tipo", length = 20, nullable = false)
    private String tipo;

    // Texto y foto que se muestran en el catálogo y en el detalle
    @Column(name = "descripcion", length = 500)
    private String descripcion;

    @Column(name = "imagen_url", length = 300)
    private String imagenUrl;

    @Column(name = "precio_compra", nullable = false)
    private BigDecimal precioCompra;

    @Column(name = "precio_venta", nullable = false)
    private BigDecimal precioVenta;

    @Column(name = "stock", nullable = false)
    private Integer stock = 0;

    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo = 5;

    @Column(name = "estado", nullable = false)
    private Boolean estado = true;
}