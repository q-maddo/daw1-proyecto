package com.cibertec.techstore.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.model.TipoUsuario;
import com.cibertec.techstore.repository.TipoUsuarioRepository;

@Service
public class TipoUsuarioService {

    @Autowired
    private TipoUsuarioRepository repo;

    public List<TipoUsuario> listar() {
        return repo.findAll();
    }

    public TipoUsuario buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }
}
