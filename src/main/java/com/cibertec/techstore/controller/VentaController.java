package com.cibertec.techstore.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.dto.VentaDetalle;
import com.cibertec.techstore.service.VentaService;

// Las ventas solo se consultan: se generan solas cuando un pedido se paga (solo ADMIN)
@RestController
@RequestMapping("/api/ventas")
@CrossOrigin(origins = "*")
public class VentaController {

    @Autowired
    private VentaService service;

    // Pestaña Ventas. Ej: /api/ventas?texto=B001&rango=ANIO&page=1
    // texto busca por comprobante, cliente o N° de pedido
    @GetMapping
    public ResponseEntity<?> listar(
            @RequestParam(required = false) String texto,
            @RequestParam(defaultValue = "30DIAS") String rango,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "8") int size) {
        try {
            return ResponseEntity.ok(service.listar(texto, rango, page, size));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaDetalle> buscarPorId(@PathVariable Integer id) {
        VentaDetalle v = service.buscarPorId(id);
        return v == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(v);
    }
}