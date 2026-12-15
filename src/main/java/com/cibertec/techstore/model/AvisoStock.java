package com.cibertec.techstore.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

// "Avísame cuando vuelva": al ingresar stock se marca como notificado
@Entity
@Table(name = "avisos_stock")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AvisoStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "notificado", nullable = false)
    private Boolean notificado = false;

    @Column(name = "fecha_notificado")
    private LocalDateTime fechaNotificado;
}