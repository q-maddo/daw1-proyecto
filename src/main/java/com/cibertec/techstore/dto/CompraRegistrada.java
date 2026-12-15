package com.cibertec.techstore.dto;

import java.util.List;

import lombok.*;

// Respuesta al registrar: la compra y lo que el Kardex anotó
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompraRegistrada {

    private CompraDetalle compra;
    private List<MovimientoCompra> movimientos;
}