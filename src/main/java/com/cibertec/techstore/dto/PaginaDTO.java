package com.cibertec.techstore.dto;

import java.util.List;

import org.springframework.data.domain.Page;

import lombok.*;

// Respuesta estándar de las listas: la página pedida y el total de registros.
// "page" empieza en 1 (como lo muestra el front).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaginaDTO<T> {

    private List<T> content;
    private int page;
    private int size;
    private long total;

    public static <T> PaginaDTO<T> de(Page<T> p) {
        return new PaginaDTO<>(p.getContent(), p.getNumber() + 1, p.getSize(), p.getTotalElements());
    }
}