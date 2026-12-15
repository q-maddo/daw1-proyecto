package com.cibertec.techstore.controller;

import java.time.LocalDate;
import java.util.Map;
import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.service.ReporteService;

// Pantalla Reportes. Todo /api/reportes es solo ADMIN (lo define SecurityConfig).
// Todos aceptan rango (HOY, 7DIAS, 30DIAS, MES, ANIO, TODO) y opcionalmente desde/hasta (yyyy-MM-dd).
@RestController
@RequestMapping("/api/reportes")
@CrossOrigin(origins = "*")
public class ReporteController {

    @Autowired
    private ReporteService service;

    @GetMapping("/resumen")
    public ResponseEntity<?> resumen(
            @RequestParam(defaultValue = "MES") String rango,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ok(() -> service.resumen(rango, desde, hasta));
    }

    @GetMapping("/caja")
    public ResponseEntity<?> caja(
            @RequestParam(defaultValue = "MES") String rango,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ok(() -> service.caja(rango, desde, hasta));
    }

    @GetMapping("/margen")
    public ResponseEntity<?> margen(
            @RequestParam(defaultValue = "MES") String rango,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ok(() -> service.margen(rango, desde, hasta));
    }

    @GetMapping("/descuentos")
    public ResponseEntity<?> descuentos(
            @RequestParam(defaultValue = "MES") String rango,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ok(() -> service.descuentos(rango, desde, hasta));
    }

    // Ej: /api/reportes/auditoria?rango=MES&filtro=ALERTA_MARGEN&texto=B001&page=1
    // filtro: TODAS, CON_CUPON, SIN_CUPON o ALERTA_MARGEN. Páginas de 10.
    @GetMapping("/auditoria")
    public ResponseEntity<?> auditoria(
            @RequestParam(defaultValue = "MES") String rango,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) String texto,
            @RequestParam(defaultValue = "TODAS") String filtro,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ok(() -> service.auditoria(rango, desde, hasta, texto, filtro, page, size));
    }

    @GetMapping("/mapa-calor")
    public ResponseEntity<?> mapaCalor(
            @RequestParam(defaultValue = "MES") String rango,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ok(() -> service.mapaCalor(rango, desde, hasta));
    }

    private ResponseEntity<?> ok(Supplier<Object> consulta) {
        try {
            return ResponseEntity.ok(consulta.get());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }
}