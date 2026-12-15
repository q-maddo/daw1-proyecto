package com.cibertec.techstore.dto;

import java.time.LocalDateTime;

import lombok.*;

// Un aviso del cliente. notificado=true es lo que se ve en su campana.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AvisoDTO {

    private Integer id;
    private Integer productoId;
    private String codigoSku;
    private String producto;
    private String imagenUrl;
    private Integer stock;
    private LocalDateTime fecha;
    private Boolean notificado;
    private LocalDateTime fechaNotificado;
}