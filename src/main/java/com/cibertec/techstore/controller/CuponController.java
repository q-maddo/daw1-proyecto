package com.cibertec.techstore.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.dto.CuponDTO;
import com.cibertec.techstore.dto.CuponRequest;
import com.cibertec.techstore.service.CuponService;

// Pantalla Promociones. Todo /api/cupones es solo ADMIN (lo define SecurityConfig)
@RestController
@RequestMapping("/api/cupones")
@CrossOrigin(origins = "*")
public class CuponController {

    @Autowired
    private CuponService service;

    // Ej: /api/cupones?texto=soft&vista=DESACTIVADOS&page=1  (vista: ACTIVOS por defecto o DESACTIVADOS)
    @GetMapping
    public ResponseEntity<?> listar(
            @RequestParam(required = false) String texto,
            @RequestParam(defaultValue = "ACTIVOS") String vista,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.listar(texto, vista, page, size));
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody CuponRequest req) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req));
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    // Pausar o reactivar. Body: {"activo": false}
    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Integer id, @RequestBody Map<String, Boolean> body) {
        if (body.get("activo") == null) {
            return error(new IllegalArgumentException("Indica activo: true o false"));
        }
        CuponDTO c = service.cambiarEstado(id, body.get("activo"));
        return c == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(c);
    }

    private ResponseEntity<?> error(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
    }
}