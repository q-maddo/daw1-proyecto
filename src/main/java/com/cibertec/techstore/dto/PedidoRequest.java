package com.cibertec.techstore.dto;

import java.util.List;

import lombok.*;

// Lo que envía el checkout. Los precios nunca vienen del navegador.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PedidoRequest {

    private String direccionEnvio;
    private String distrito;
    private String telefonoContacto;
    private String metodoPago;          // TARJETA, YAPE o EFECTIVO
    private String codigoCupon;         // opcional
    private List<CarritoItem> items;
}