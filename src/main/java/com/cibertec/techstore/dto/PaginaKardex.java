package com.cibertec.techstore.dto;

import lombok.*;

// Página de movimientos + totales de TODO lo que cumple los filtros (no solo de la página)
@Getter
@Setter
public class PaginaKardex extends PaginaDTO<MovimientoKardex> {

    private long totalEntradas;
    private long totalSalidas;
    private long neto;

    public PaginaKardex(PaginaDTO<MovimientoKardex> base, long totalEntradas, long totalSalidas) {
        super(base.getContent(), base.getPage(), base.getSize(), base.getTotal());
        this.totalEntradas = totalEntradas;
        this.totalSalidas = totalSalidas;
        this.neto = totalEntradas - totalSalidas;
    }
}