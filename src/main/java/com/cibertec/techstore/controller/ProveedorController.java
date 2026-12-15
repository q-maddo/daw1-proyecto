package com.cibertec.techstore.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.model.Proveedor;
import com.cibertec.techstore.service.ProveedorService;

@RestController
@RequestMapping("/api/proveedores")
@CrossOrigin(origins = "*")
public class ProveedorController {

    @Autowired
    private ProveedorService service;

    @GetMapping
    public List<Proveedor> listar(@RequestParam(defaultValue = "ACTIVOS") String vista) {
        return service.listar(vista);
    }

    @GetMapping("/buscar")
    public List<Proveedor> buscar(@RequestParam String texto, @RequestParam(defaultValue = "ACTIVOS") String vista) {
        return service.buscar(texto, vista);
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Integer id, @RequestBody Map<String, Boolean> body) {
        if (body.get("activo") == null) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Indica activo: true o false"));
        }
        Proveedor p = service.cambiarEstado(id, body.get("activo"));
        return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Proveedor> buscarPorId(@PathVariable Integer id) {
        Proveedor p = service.buscarPorId(id);
        return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Proveedor agregar(@RequestBody Proveedor proveedor) {
        return service.agregar(proveedor);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Proveedor> actualizar(@PathVariable Integer id, @RequestBody Proveedor proveedor) {
        Proveedor p = service.actualizar(id, proveedor);
        return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}