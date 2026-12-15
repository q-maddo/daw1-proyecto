package com.cibertec.techstore.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.dto.CarritoItem;
import com.cibertec.techstore.dto.PedidoDetalle;
import com.cibertec.techstore.dto.PedidoRequest;
import com.cibertec.techstore.service.PedidoService;

@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "*")
public class PedidoController {

    @Autowired
    private PedidoService service;

    // Carrito: precios, stock, descuento, IGV y total. Body: [{productoId, cantidad}]. Cupón opcional: ?cupon=SOFT20
    @PostMapping("/calcular")
    public ResponseEntity<?> calcular(@RequestBody List<CarritoItem> items,
                                      @RequestParam(required = false) String cupon) {
        try {
            return ResponseEntity.ok(service.calcular(items, cupon));
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    // CLIENTE: "Mis pedidos". Ej: /api/pedidos/mis?estado=PENDIENTE&page=1&size=6
    @GetMapping("/mis")
    public ResponseEntity<?> misPedidos(
            @RequestParam(required = false) String estado,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int size,
            Authentication auth) {
        try {
            return ResponseEntity.ok(service.misPedidos(auth.getName(), estado, page, size));
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    // ADMIN: pedidos con filtros. Ej: /api/pedidos?estado=PAGADO&texto=maria&rango=30DIAS&page=1
    // rango: HOY, 30DIAS, ANIO o TODO. Trae los conteos del pipeline en "conteos".
    @GetMapping
    public ResponseEntity<?> listar(
            @RequestParam(defaultValue = "TODOS") String estado,
            @RequestParam(required = false) String texto,
            @RequestParam(defaultValue = "30DIAS") String rango,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "8") int size) {
        try {
            return ResponseEntity.ok(service.listarAdmin(estado, texto, rango, desde, hasta, page, size));
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    // Detalle de un pedido (el cliente solo ve los suyos)
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Integer id, Authentication auth) {
        try {
            PedidoDetalle p = service.buscarPorId(id, auth.getName(), esAdmin(auth));
            return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    // Confirmar pedido. Body: direccionEnvio, distrito, telefonoContacto, metodoPago, items
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody PedidoRequest req, Authentication auth) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req, auth.getName()));
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    // Pago simulado
    @PostMapping("/{id}/pagar")
    public ResponseEntity<?> pagar(@PathVariable Integer id, Authentication auth) {
        try {
            return ResponseEntity.ok(service.pagar(id, auth.getName()));
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelar(@PathVariable Integer id, Authentication auth) {
        try {
            return ResponseEntity.ok(service.cancelar(id, auth.getName(), esAdmin(auth)));
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    // Solo ADMIN
    @PutMapping("/{id}/entregar")
    public ResponseEntity<?> entregar(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(service.entregar(id));
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    private boolean esAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private ResponseEntity<?> error(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
    }
}