package com.cibertec.techstore.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.*;

// Borrador de compra. "codigo" es el BOR-0001 que se muestra al usuario.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BorradorDTO {

    private Integer id;
    private String codigo;
    private Integer proveedorId;
    private String proveedor;
    private Integer cantidadProductos;
    private List<ItemBorrador> items;
    private BigDecimal subtotal;
    private BigDecimal igv;
    private BigDecimal total;
    private LocalDateTime creado;
    private LocalDateTime actualizado;
}