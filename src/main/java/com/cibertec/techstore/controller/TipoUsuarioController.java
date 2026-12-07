package com.cibertec.techstore.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.model.TipoUsuario;
import com.cibertec.techstore.service.TipoUsuarioService;

@RestController
@RequestMapping("/api/tipos-usuario")
@CrossOrigin(origins = "*")
public class TipoUsuarioController {

    @Autowired
    private TipoUsuarioService service;

    @GetMapping
    public List<TipoUsuario> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoUsuario> buscarPorId(@PathVariable Integer id) {
        TipoUsuario t = service.buscarPorId(id);
        return t == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(t);
    }
}
