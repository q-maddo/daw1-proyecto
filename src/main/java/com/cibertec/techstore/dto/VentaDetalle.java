package com.cibertec.techstore.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.*;

// Detalle de una venta. Sin datos internos (costos, proveedor, usuario).
@Getter
@Setter
@NoArgsConstructor
public class VentaDetalle {

    private Integer id;
    private String numeroComprobante;
    private String tipoComprobante;
    private Integer pedidoId;
    private String cliente;
    private LocalDateTime fecha;
    private List<ItemPedidoDTO> items;
    private BigDecimal subtotal;
    private BigDecimal igv;
    private BigDecimal total;
    private String codigoCupon;
    private BigDecimal descuento;
}