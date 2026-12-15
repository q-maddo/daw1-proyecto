package com.cibertec.techstore.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.*;

// Fila de la pestaña Ventas. El orden de los campos coincide con la consulta de VentaRepository.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VentaResumen {

    private Integer id;
    private String numeroComprobante;
    private String tipoComprobante;
    private Integer pedidoId;          // pedido del que nació (null en ventas antiguas)
    private String cliente;
    private LocalDateTime fecha;
    private BigDecimal subtotal;
    private BigDecimal igv;
    private BigDecimal total;
}