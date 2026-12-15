package com.cibertec.techstore.controller;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.dto.HistorialPrecioDTO;
import com.cibertec.techstore.dto.ProductoAdmin;
import com.cibertec.techstore.dto.ProductoRequest;
import com.cibertec.techstore.service.ProductoService;

// Todo /api/productos es solo ADMIN (lo define SecurityConfig)
@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
public class ProductoController {

    @Autowired
    private ProductoService service;

    // Lista con filtros. Ej: /api/productos?texto=lap&categoriaId=1&estado=BAJO&page=1&size=8
    // estado: TODOS (solo activos), ACTIVO, INACTIVO (pestaña Desactivados), BAJO o AGOTADO
    // Compras usa: /api/productos?proveedorId=1&estado=ACTIVO&size=100
    @GetMapping
    public ResponseEntity<?> listar(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) Integer categoriaId,
            @RequestParam(required = false) Integer proveedorId,
            @RequestParam(defaultValue = "TODOS") String estado,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "8") int size) {
        try {
            return ResponseEntity.ok(service.listar(texto, categoriaId, proveedorId, estado, page, size));
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    // "Reponer ahora": productos en o bajo su mínimo, los más críticos primero
    @GetMapping("/stock-bajo")
    public List<ProductoAdmin> stockBajo() {
        return service.stockBajo();
    }

    // Descarga CSV. Con ids=1,2,3 exporta esos; sin ids, todo lo que cumpla los filtros
    @GetMapping("/exportar")
    public ResponseEntity<?> exportar(
            @RequestParam(required = false) List<Integer> ids,
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) Integer categoriaId,
            @RequestParam(required = false) Integer proveedorId,
            @RequestParam(defaultValue = "TODOS") String estado) {
        try {
            byte[] csv = service.exportar(ids, texto, categoriaId, proveedorId, estado)
                    .getBytes(StandardCharsets.UTF_8);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"productos.csv\"")
                    .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                    .body(csv);
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoAdmin> buscarPorId(@PathVariable Integer id) {
        ProductoAdmin p = service.buscarPorId(id);
        return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
    }

    // Historial de cambios de precio (venta y compra), el más reciente primero
    @GetMapping("/{id}/historial-precios")
    public ResponseEntity<List<HistorialPrecioDTO>> historialPrecios(@PathVariable Integer id) {
        List<HistorialPrecioDTO> h = service.historialPrecios(id);
        return h == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(h);
    }

    // Nuevo producto. Con registrarStockInicial=true y stockInicial>0 nace con stock y deja su ENTRADA en el Kardex
    @PostMapping
    public ResponseEntity<?> agregar(@RequestBody ProductoRequest req, Authentication auth) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.agregar(req, auth.getName()));
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    // Desactivación masiva. Body: {"ids":[1,2,3]}
    @PutMapping("/desactivar")
    public ResponseEntity<?> desactivar(@RequestBody Map<String, List<Integer>> body) {
        try {
            return ResponseEntity.ok(Map.of("desactivados", service.desactivar(body.get("ids"))));
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody ProductoRequest req,
                                        Authentication auth) {
        try {
            ProductoAdmin p = service.actualizar(id, req, auth.getName());
            return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    // Interruptor "Activo". Body: {"activo": true}
    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Integer id, @RequestBody Map<String, Boolean> body) {
        if (body.get("activo") == null) {
            return error(new IllegalArgumentException("Indica activo: true o false"));
        }
        ProductoAdmin p = service.cambiarEstado(id, body.get("activo"));
        return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
    }

    // Soft delete: es lo mismo que desactivar
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        return service.cambiarEstado(id, false) != null
                ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    private ResponseEntity<?> error(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
    }
}