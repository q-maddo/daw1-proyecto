package com.cibertec.techstore.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.dto.ProductoCatalogo;
import com.cibertec.techstore.service.CatalogoService;

@RestController
@RequestMapping("/api/catalogo")
@CrossOrigin(origins = "*")
public class CatalogoController {

    @Autowired
    private CatalogoService service;

    // Lista para el catálogo de la tienda
    @GetMapping
    public List<ProductoCatalogo> listar() {
        return service.listar();
    }

    // Datos para la página "Ver detalle"
    @GetMapping("/{id}")
    public ResponseEntity<ProductoCatalogo> buscarPorId(@PathVariable Integer id) {
        ProductoCatalogo p = service.buscarPorId(id);
        return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
    }
}