package com.cibertec.techstore.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.*;

// Producto tal como lo ve el administrador. Los cálculos (margen, estado, nivel) los hace la API.
@Getter
@Setter
@NoArgsConstructor
public class ProductoAdmin {

    private Integer id;
    private String codigoSku;
    private String nombre;
    private String marca;
    private String tipo;               // FISICO o SOFTWARE
    private String descripcion;
    private String imagenUrl;
    private Integer categoriaId;
    private String categoria;
    private Integer proveedorId;
    private String proveedor;
    private BigDecimal precioCompra;   // sin IGV
    private BigDecimal precioVenta;    // sin IGV
    private Integer margen;            // % sobre el precio de venta
    private Integer stock;
    private Integer stockMinimo;
    private String estadoStock;        // AGOTADO, BAJO u OK
    private Integer nivelStock;        // 0 a 100, para la barra de stock
    private Integer cantidadSugerida;  // cuánto pedir para llegar a 3 veces el mínimo
    private Boolean activo;
    private List<Integer> evolucionStock;  // stock_actual de cada movimiento del Kardex (para el mini-gráfico)
}