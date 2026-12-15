package com.cibertec.techstore.dto;

import java.math.BigDecimal;

import lombok.*;

// Datos del formulario de producto.
// El stock NO se edita: solo puede nacer con un stock inicial si se activa el toggle.
@Getter
@Setter
@NoArgsConstructor
public class ProductoRequest {

    private String codigoSku;
    private String nombre;
    private String marca;
    private String tipo;
    private String descripcion;
    private String imagenUrl;
    private Integer categoriaId;
    private Integer proveedorId;
    private BigDecimal precioCompra;
    private BigDecimal precioVenta;
    private Integer stockMinimo;

    // Toggle "Registrar stock inicial". Si está apagado, el stock inicial debe ser 0 o venir vacío.
    private Boolean registrarStockInicial;
    private Integer stockInicial;
}