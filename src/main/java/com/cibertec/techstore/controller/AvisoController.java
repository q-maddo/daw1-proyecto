package com.cibertec.techstore.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.dto.AvisoDTO;
import com.cibertec.techstore.service.AvisoStockService;

// Solo CLIENTE (lo define SecurityConfig)
@RestController
@RequestMapping("/api/avisos")
@CrossOrigin(origins = "*")
public class AvisoController {

    @Autowired
    private AvisoStockService service;

    // Campana del cliente. Los que traen notificado=true son "ya volvió el stock"
    @GetMapping
    public List<AvisoDTO> misAvisos(Authentication auth) {
        return service.misAvisos(auth.getName());
    }

    // Botón "Avísame cuando vuelva"
    @PostMapping("/{productoId}")
    public ResponseEntity<?> crear(@PathVariable Integer productoId, Authentication auth) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(auth.getName(), productoId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }
}