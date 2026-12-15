package com.cibertec.techstore.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarritoItem {

    private Integer productoId;
    private Integer cantidad;
}