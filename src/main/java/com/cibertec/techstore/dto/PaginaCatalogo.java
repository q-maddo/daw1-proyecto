package com.cibertec.techstore.dto;

import java.util.List;
import lombok.*;

// Página de la tienda + cuántos productos hay por categoría y por marca (para la barra lateral)
@Getter @Setter
public class PaginaCatalogo extends PaginaDTO<ProductoCatalogo> {

    private List<CategoriaCatalogo> categorias;
    private List<MarcaCatalogo> marcas;

    public PaginaCatalogo(List<ProductoCatalogo> content, int page, int size, long total,
                          List<CategoriaCatalogo> categorias, List<MarcaCatalogo> marcas) {
        super(content, page, size, total);
        this.categorias = categorias;
        this.marcas = marcas;
    }
}