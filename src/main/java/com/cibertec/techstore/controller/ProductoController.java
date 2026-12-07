package com.cibertec.techstore.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.model.Producto;
import com.cibertec.techstore.service.ProductoService;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
public class ProductoController {

    @Autowired
    private ProductoService service;

    @GetMapping
    public List<Producto> listar() {
        return service.listar();
    }

    @GetMapping("/buscar")
    public List<Producto> buscar(@RequestParam String texto) {
        return service.buscar(texto);
    }

    @GetMapping("/categoria/{idCategoria}")
    public List<Producto> porCategoria(@PathVariable Integer idCategoria) {
        return service.porCategoria(idCategoria);
    }

    @GetMapping("/stock-bajo")
    public List<Producto> stockBajo() {
        return service.stockBajo();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> buscarPorId(@PathVariable Integer id) {
        Producto p = service.buscarPorId(id);
        return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto agregar(@RequestBody Producto producto) {
        return service.agregar(producto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizar(@PathVariable Integer id, @RequestBody Producto producto) {
        Producto p = service.actualizar(id, producto);
        return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}