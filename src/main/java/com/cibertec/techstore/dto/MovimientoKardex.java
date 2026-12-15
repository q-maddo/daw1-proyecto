package com.cibertec.techstore.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.*;

// Un movimiento del Kardex con todo lo que muestran la fila y el panel de detalle
@Getter
@Setter
@NoArgsConstructor
public class MovimientoKardex {

    private Integer id;
    private LocalDateTime fecha;
    private Integer productoId;
    private String codigoSku;
    private String producto;
    private String categoria;
    private Integer stockMinimo;
    private String tipo;               // ENTRADA o SALIDA
    private String origen;             // COMPRA, VENTA o STOCK INICIAL
    private String documento;          // F001-000087, B001-000417 o null
    private Integer cantidad;
    private Integer stockAnterior;
    private Integer stockActual;
    private Boolean bajoMinimo;        // true si el stock quedó en o bajo su mínimo
    private String parteEtiqueta;      // "Proveedor", "Cliente" o null
    private String parte;
    private String precioEtiqueta;     // "Costo unitario", "Precio de venta unitario" o null
    private BigDecimal precioUnitario;
    private BigDecimal valor;          // precio unitario x cantidad (sin IGV)
    private String responsable;
    private Integer idCompra;
    private Integer idVenta;
}