package com.cibertec.techstore.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class MarcaCatalogo {
    private String nombre;
    private Long cantidad;   // productos de esa marca dentro de los filtros actuales
}