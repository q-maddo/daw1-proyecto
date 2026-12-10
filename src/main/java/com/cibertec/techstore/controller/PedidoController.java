package com.cibertec.techstore.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.model.Pedido;
import com.cibertec.techstore.service.PedidoService;

@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "*")
public class PedidoController {

    @Autowired
    private PedidoService service;

    // ADMIN: todos los pedidos
    @GetMapping
    public List<Pedido> listar() {
        return service.listar();
    }

    // CLIENTE: sus pedidos ("Mis pedidos")
    @GetMapping("/mis")
    public List<Pedido> misPedidos(Authentication auth) {
        return service.misPedidos(auth.getName());
    }

    // Detalle de un pedido (el cliente solo ve los suyos)
    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Integer id, Authentication auth) {
        Pedido p = service.buscarPorId(id, auth.getName(), esAdmin(auth));
        return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
    }

    // Finalizar compra. Body: metodoPago, direccionEnvio y detalles [{producto:{id}, cantidad}]
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Pedido pedido, Authentication auth) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(pedido, auth.getName()));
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