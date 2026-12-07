package com.cibertec.techstore.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.model.VistaKardex;
import com.cibertec.techstore.service.KardexService;

@RestController
@RequestMapping("/api/kardex")
@CrossOrigin(origins = "*")
public class KardexController {

    @Autowired
    private KardexService service;

    // Ejemplos: /api/kardex
    //           /api/kardex?sku=LAP-001
    //           /api/kardex?desde=2026-05-01&hasta=2026-05-31
    //           /api/kardex?sku=LAP-001&desde=2026-05-01
    @GetMapping
    public List<VistaKardex> listar(
            @RequestParam(required = false) String sku,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return service.listar(sku, desde, hasta);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VistaKardex> buscarPorId(@PathVariable Integer id) {
        VistaKardex k = service.buscarPorId(id);
        return k == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(k);
    }
}
