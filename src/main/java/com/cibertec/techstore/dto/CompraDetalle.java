package com.cibertec.techstore.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lombok.*;

// Detalle de una compra. precioUnitario de cada ítem es el costo sin IGV.
@Getter
@Setter
@NoArgsConstructor
public class CompraDetalle {

    private Integer id;
    private String numeroComprobante;
    private String tipoComprobante;
    private Integer proveedorId;
    private String proveedor;
    private String ruc;
    private LocalDate fecha;
    private String registradoPor;
    private List<ItemPedidoDTO> items;
    private BigDecimal subtotal;
    private BigDecimal igv;
    private BigDecimal total;
}