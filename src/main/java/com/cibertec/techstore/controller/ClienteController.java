package com.cibertec.techstore.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.dto.ClienteRequest;
import com.cibertec.techstore.model.Cliente;
import com.cibertec.techstore.service.ClienteService;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*")
public class ClienteController {

    @Autowired
    private ClienteService service;

    @GetMapping
    public List<Cliente> listar(@RequestParam(defaultValue = "ACTIVOS") String vista) {
        return service.listar(vista);
    }

    @GetMapping("/buscar")
    public List<Cliente> buscar(@RequestParam String texto, @RequestParam(defaultValue = "ACTIVOS") String vista) {
        return service.buscar(texto, vista);
    }

    // Desactivar o reactivar. Body: {"activo": true}
    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Integer id, @RequestBody Map<String, Boolean> body) {
        if (body.get("activo") == null) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Indica activo: true o false"));
        }
        Cliente c = service.cambiarEstado(id, body.get("activo"));
        return c == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(c);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> buscarPorId(@PathVariable Integer id) {
        Cliente c = service.buscarPorId(id);
        return c == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(c);
    }

    // Body: {dniRuc, nombres, apellidos, telefono, crearCuenta?, username?, password?}
    @PostMapping
    public ResponseEntity<?> agregar(@RequestBody ClienteRequest req) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.agregarConCuenta(req));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cliente> actualizar(@PathVariable Integer id, @RequestBody Cliente cliente) {
        Cliente c = service.actualizar(id, cliente);
        return c == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(c);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}