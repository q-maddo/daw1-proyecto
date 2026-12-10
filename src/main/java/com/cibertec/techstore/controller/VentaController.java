package com.cibertec.techstore.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.model.Venta;
import com.cibertec.techstore.service.VentaService;

// Las ventas solo se consultan: se generan solas cuando un pedido se paga
@RestController
@RequestMapping("/api/ventas")
@CrossOrigin(origins = "*")
public class VentaController {

    @Autowired
    private VentaService service;

    @GetMapping
    public List<Venta> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Venta> buscarPorId(@PathVariable Integer id) {
        Venta v = service.buscarPorId(id);
        return v == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(v);
    }
}