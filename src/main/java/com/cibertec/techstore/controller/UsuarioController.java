package com.cibertec.techstore.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.model.Usuario;
import com.cibertec.techstore.service.UsuarioService;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    @Autowired
    private UsuarioService service;

    // vista: ACTIVOS (por defecto) o DESACTIVADOS
    @GetMapping
    public List<Usuario> listar(@RequestParam(defaultValue = "ACTIVOS") String vista) {
        return service.listar(vista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarPorId(@PathVariable Integer id) {
        Usuario u = service.buscarPorId(id);
        return u == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(u);
    }

    @PostMapping
    public ResponseEntity<?> agregar(@RequestBody Usuario usuario) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.agregar(usuario));
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody Usuario usuario) {
        try {
            Usuario u = service.actualizar(id, usuario);
            return u == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(u);
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    // Desactivar o reactivar. Body: {"activo": true}
    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Integer id, @RequestBody Map<String, Boolean> body,
                                           Authentication auth) {
        if (body.get("activo") == null) {
            return error(new IllegalArgumentException("Indica activo: true o false"));
        }
        try {
            Usuario u = service.cambiarEstado(id, body.get("activo"), auth.getName());
            return u == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(u);
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    // Soft delete: es lo mismo que desactivar
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Integer id, Authentication auth) {
        try {
            return service.cambiarEstado(id, false, auth.getName()) != null
                    ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return error(e);
        }
    }

    private ResponseEntity<?> error(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
    }
}