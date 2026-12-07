package com.cibertec.techstore.model;

import java.time.LocalDate;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.*;
import lombok.*;

/** Mapea la vista vista_kardex (solo lectura, no se inserta ni se modifica). */
@Entity
@Immutable
@Table(name = "vista_kardex")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VistaKardex {

    @Id
    private Integer id;

    @Column(name = "producto")
    private String producto;

    @Column(name = "codigo_sku")
    private String codigoSku;

    @Column(name = "fecha")
    private LocalDate fecha;

    @Column(name = "tipo_movimiento")
    private String tipoMovimiento;

    @Column(name = "origen")
    private String origen;

    @Column(name = "documento_ref")
    private String documentoRef;

    @Column(name = "cantidad")
    private Integer cantidad;

    @Column(name = "stock_anterior")
    private Integer stockAnterior;

    @Column(name = "stock_actual")
    private Integer stockActual;

    @Column(name = "usuario_responsable")
    private String usuarioResponsable;
}
