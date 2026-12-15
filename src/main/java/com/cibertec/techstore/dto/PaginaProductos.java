package com.cibertec.techstore.dto;

import lombok.*;

// Página de productos + datos de la cabecera ("N productos · M bajo su stock mínimo")
@Getter
@Setter
public class PaginaProductos extends PaginaDTO<ProductoAdmin> {

    private long totalActivos;
    private long totalStockBajo;

    public PaginaProductos(PaginaDTO<ProductoAdmin> base, long totalActivos, long totalStockBajo) {
        super(base.getContent(), base.getPage(), base.getSize(), base.getTotal());
        this.totalActivos = totalActivos;
        this.totalStockBajo = totalStockBajo;
    }
}