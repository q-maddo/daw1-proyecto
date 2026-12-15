package com.cibertec.techstore.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.*;

// Compra guardada a medias. No mueve stock ni Kardex hasta que se registra la compra.
@Entity
@Table(name = "compra_borrador")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompraBorrador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_proveedor", nullable = false)
    private Proveedor proveedor;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "creado", nullable = false, updatable = false)
    private LocalDateTime creado;

    @Column(name = "actualizado", nullable = false)
    private LocalDateTime actualizado;

    @OneToMany(mappedBy = "borrador", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DetalleCompraBorrador> detalles = new ArrayList<>();
}