package com.cibertec.techstore.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaCatalogo {

    private Integer id;
    private String nombre;
    private Long cantidad;   // productos activos de la categoría
}