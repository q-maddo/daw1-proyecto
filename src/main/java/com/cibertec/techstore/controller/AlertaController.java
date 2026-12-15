package com.cibertec.techstore.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.cibertec.techstore.dto.AlertaDTO;
import com.cibertec.techstore.service.AlertaService;

// Campana del admin. Solo ADMIN (lo define SecurityConfig)
@RestController
@RequestMapping("/api/alertas")
@CrossOrigin(origins = "*")
public class AlertaController {

    @Autowired
    private AlertaService service;

    @GetMapping
    public List<AlertaDTO> listar() {
        return service.listar();
    }
}