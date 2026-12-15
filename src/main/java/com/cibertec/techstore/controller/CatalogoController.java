package com.cibertec.techstore.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.dto.CategoriaCatalogo;
import com.cibertec.techstore.dto.PaginaCatalogo;
import com.cibertec.techstore.dto.ProductoCatalogo;
import com.cibertec.techstore.dto.ResumenCatalogo;
import com.cibertec.techstore.service.CatalogoService;

// Endpoints públicos de la tienda (no piden login)
@RestController
@RequestMapping("/api/catalogo")
@CrossOrigin(origins = "*")
public class CatalogoController {

    @Autowired
    private CatalogoService service;


    @GetMapping
    public ResponseEntity<?> listar(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) Integer categoriaId,
            @RequestParam(required = false) List<String> marca,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax,
            @RequestParam(defaultValue = "relevancia") String orden,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "9") int size) {
        try {
            PaginaCatalogo pagina = service.listar(texto, categoriaId, marca, precioMin, precioMax, orden, page, size);
            return ResponseEntity.ok(pagina);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    // Cabecera de la tienda: productos, unidades en stock y rango de precios (para el slider)
    @GetMapping("/resumen")
    public ResumenCatalogo resumen() {
        return service.resumen();
    }

    // Botones de categoría con su cantidad de productos
    @GetMapping("/categorias")
    public List<CategoriaCatalogo> categorias() {
        return service.categorias();
    }

    // Página "Ver detalle"
    @GetMapping("/{id}")
    public ResponseEntity<ProductoCatalogo> buscarPorId(@PathVariable Integer id) {
        ProductoCatalogo p = service.buscarPorId(id);
        return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
    }

    // "También te puede interesar" (por defecto 4)
    @GetMapping("/{id}/relacionados")
    public ResponseEntity<List<ProductoCatalogo>> relacionados(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "4") int limite) {
        List<ProductoCatalogo> lista = service.relacionados(id, limite);
        return lista == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(lista);
    }
}