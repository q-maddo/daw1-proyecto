package com.cibertec.techstore.dto;

import java.util.List;

import lombok.*;

// Sirve para calcular, registrar la compra y guardar un borrador.
// borradorId: si la compra viene de un borrador, se elimina al registrarla.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompraRequest {

    private Integer proveedorId;
    private List<CompraItem> items;
    private Integer borradorId;
}