package com.cibertec.techstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.*;

// Pedido del cliente. Estados: PENDIENTE -> PAGADO -> ENTREGADO (o CANCELADO).
// Solo al pagar se genera la Venta y se mueve el stock.
@Entity
@Table(name = "pedidos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "subtotal", nullable = false)
    private BigDecimal subtotal;

    @Column(name = "igv", nullable = false)
    private BigDecimal igv;

    @Column(name = "total", nullable = false)
    private BigDecimal total;

    @Column(name = "estado_pedido", length = 20, nullable = false)
    private String estadoPedido = "PENDIENTE";

    // Datos simulados del checkout, no se cobra nada real
    @Column(name = "metodo_pago", length = 30, nullable = false)
    private String metodoPago;

    @Column(name = "direccion_envio", length = 200, nullable = false)
    private String direccionEnvio;

    // Id de la venta que se crea al pagar (null mientras esté pendiente)
    @Column(name = "id_venta")
    private Integer idVenta;
    
    // Datos del checkout
    @Column(name = "distrito", length = 60, nullable = false)
    private String distrito = "";

    @Column(name = "telefono_contacto", length = 20, nullable = false)
    private String telefonoContacto = "";

    // Línea de tiempo del pedido (null mientras no ocurra)
    @Column(name = "fecha_pago")
    private LocalDateTime fechaPago;

    @Column(name = "fecha_entrega")
    private LocalDateTime fechaEntrega;

    @Column(name = "fecha_cancelacion")
    private LocalDateTime fechaCancelacion;
    
    @Column(name = "id_cupon")
    private Integer idCupon;

    @Column(name = "codigo_cupon", length = 30)
    private String codigoCupon;

    // Monto descontado, sin IGV
    @Column(name = "descuento", nullable = false)
    private BigDecimal descuento = BigDecimal.ZERO;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<DetallePedido> detalles = new ArrayList<>();
}