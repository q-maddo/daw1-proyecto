package com.cibertec.techstore.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.dto.BorradorDTO;
import com.cibertec.techstore.dto.CompraDetalle;
import com.cibertec.techstore.dto.CompraRequest;
import com.cibertec.techstore.service.CompraService;

// Todo /api/compras es solo ADMIN (lo define SecurityConfig)
@RestController
@RequestMapping("/api/compras")
@CrossOrigin(origins = "*")
public class CompraController {

    @Autowired
    private CompraService service;

    // ---------- Historial ----------

    // Ej: /api/compras?texto=Tech&page=1  (busca por N° de factura o proveedor)
    @GetMapping
    public ResponseEntity<?> listar(
            @RequestParam(required = false) String texto,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.listar(texto, page, size));
    }

    // N° que tendrá la próxima compra
    @GetMapping("/siguiente-numero")
    public Map<String, String> siguienteNumero() {
        return Map.of("numero", service.siguienteNumero());
    }

    // Detalle por número de documento: lo usa el enlace del Kardex
    @GetMapping("/numero/{numero}")
    public ResponseEntity<CompraDetalle> buscarPorNumero(@PathVariable String numero) {
        CompraDetalle c = service.buscarPorNumero(numero);
        return c == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(c);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompraDetalle> buscarPorId(@PathVariable Integer id) {
        CompraDetalle c = service.buscarPorId(id);
        return c == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(c);
    }

    // ---------- Armar y registrar ----------

    // Vista previa: stock nuevo, importes, subtotal, IGV y total. Body: {proveedorId, items:[{productoId, cantidad, precioUnitario}]}
    @PostMapping("/calcular")
    public ResponseEntity<?> calcular(@RequestBody CompraRequest req) {
        return ResponseEntity.ok(service.calcular(req));
    }

    // Registra la compra: sube el stock y el Kardex anota una ENTRADA por producto.
    // Si viene borradorId, ese borrador se elimina.
    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody CompraRequest req, Authentication auth) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(req, auth.getName()));
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    // ---------- Borradores ----------

    @GetMapping("/borradores")
    public List<BorradorDTO> listarBorradores() {
        return service.listarBorradores();
    }

    @GetMapping("/borradores/{id}")
    public ResponseEntity<BorradorDTO> buscarBorrador(@PathVariable Integer id) {
        BorradorDTO b = service.buscarBorrador(id);
        return b == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(b);
    }

    @PostMapping("/borradores")
    public ResponseEntity<?> guardarBorrador(@RequestBody CompraRequest req, Authentication auth) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.guardarBorrador(req, auth.getName()));
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    @PutMapping("/borradores/{id}")
    public ResponseEntity<?> actualizarBorrador(@PathVariable Integer id, @RequestBody CompraRequest req) {
        try {
            BorradorDTO b = service.actualizarBorrador(id, req);
            return b == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(b);
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    @DeleteMapping("/borradores/{id}")
    public ResponseEntity<Void> eliminarBorrador(@PathVariable Integer id) {
        return service.eliminarBorrador(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    private ResponseEntity<?> error(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
    }
}