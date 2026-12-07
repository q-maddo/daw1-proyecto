package com.cibertec.techstore.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.model.TipoMovimiento;
import com.cibertec.techstore.service.TipoMovimientoService;

@RestController
@RequestMapping("/api/tipos-movimiento")
@CrossOrigin(origins = "*")
public class TipoMovimientoController {

    @Autowired
    private TipoMovimientoService service;

    @GetMapping
    public List<TipoMovimiento> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoMovimiento> buscarPorId(@PathVariable Integer id) {
        TipoMovimiento t = service.buscarPorId(id);
        return t == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(t);
    }
}
