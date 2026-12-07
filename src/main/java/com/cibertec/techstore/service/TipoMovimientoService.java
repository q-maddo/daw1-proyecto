package com.cibertec.techstore.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.model.TipoMovimiento;
import com.cibertec.techstore.repository.TipoMovimientoRepository;

@Service
public class TipoMovimientoService {

    @Autowired
    private TipoMovimientoRepository repo;

    public List<TipoMovimiento> listar() {
        return repo.findAll();
    }

    public TipoMovimiento buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }
}
