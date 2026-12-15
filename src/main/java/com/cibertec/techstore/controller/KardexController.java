package com.cibertec.techstore.controller;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.dto.MovimientoKardex;
import com.cibertec.techstore.service.KardexService;

// Solo lectura: los movimientos los generan las compras, las ventas y el stock inicial (solo ADMIN)
@RestController
@RequestMapping("/api/kardex")
@CrossOrigin(origins = "*")
public class KardexController {

    @Autowired
    private KardexService service;

    // Ej: /api/kardex?texto=LAP-001&rango=30DIAS&tipo=SALIDA&origen=VENTA&page=1
    // texto busca en producto, SKU y documento. El dashboard usa: /api/kardex?rango=TODO&size=4
    @GetMapping
    public ResponseEntity<?> listar(
            @RequestParam(required = false) String texto,
            @RequestParam(defaultValue = "30DIAS") String rango,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "TODOS") String tipo,
            @RequestParam(defaultValue = "TODOS") String origen,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            return ResponseEntity.ok(service.listar(texto, rango, desde, hasta, tipo, origen, page, size));
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    // Descarga CSV con los mismos filtros
    @GetMapping("/exportar")
    public ResponseEntity<?> exportar(
            @RequestParam(required = false) String texto,
            @RequestParam(defaultValue = "30DIAS") String rango,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "TODOS") String tipo,
            @RequestParam(defaultValue = "TODOS") String origen) {
        try {
            byte[] csv = service.exportar(texto, rango, desde, hasta, tipo, origen).getBytes(StandardCharsets.UTF_8);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"kardex.csv\"")
                    .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                    .body(csv);
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    // Panel de detalle de un movimiento
    @GetMapping("/{id}")
    public ResponseEntity<MovimientoKardex> buscarPorId(@PathVariable Integer id) {
        MovimientoKardex m = service.buscarPorId(id);
        return m == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(m);
    }

    private ResponseEntity<?> error(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
    }
}