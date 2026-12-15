package com.cibertec.techstore.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.*;

// Detalle completo de un pedido. Sin datos internos (costos, proveedor, usuario).
@Getter
@Setter
@NoArgsConstructor
public class PedidoDetalle {

    private Integer id;
    private String cliente;
    private LocalDateTime fecha;
    private String estadoPedido;
    private String metodoPago;
    private String direccionEnvio;
    private String distrito;
    private String telefonoContacto;
    private List<ItemPedidoDTO> items;
    private BigDecimal subtotal;
    private BigDecimal igv;
    private BigDecimal total;
    private LocalDateTime fechaPago;
    private LocalDateTime fechaEntrega;
    private LocalDateTime fechaCancelacion;
    private String boleta;             // N° de la boleta, null mientras no se pague
    private Integer idVenta;
    private String codigoCupon;
    private BigDecimal descuento;      // sin IGV
}