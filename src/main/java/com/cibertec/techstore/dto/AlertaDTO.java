package com.cibertec.techstore.dto;

import lombok.*;

// Una alerta de la campana del admin
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AlertaDTO {

    private String tipo;       // STOCK_BAJO, PEDIDOS_PENDIENTES o CUPON_POR_VENCER
    private String mensaje;
    private Long cantidad;
    private String destino;    // pantalla a la que lleva: PRODUCTOS, PEDIDOS o PROMOCIONES
}