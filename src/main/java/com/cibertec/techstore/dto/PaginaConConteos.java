package com.cibertec.techstore.dto;

import java.util.Map;

import lombok.*;

// Página de resultados + cuántos hay en cada estado (para los botones de filtro)
@Getter
@Setter
public class PaginaConConteos<T> extends PaginaDTO<T> {

    private Map<String, Long> conteos;

    public PaginaConConteos(PaginaDTO<T> base, Map<String, Long> conteos) {
        super(base.getContent(), base.getPage(), base.getSize(), base.getTotal());
        this.conteos = conteos;
    }
}