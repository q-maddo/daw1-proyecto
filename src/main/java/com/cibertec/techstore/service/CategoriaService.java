package com.cibertec.techstore.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.model.Categoria;
import com.cibertec.techstore.repository.CategoriaRepository;

@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository repo;

    public List<Categoria> listar() {
        return repo.findAll();
    }

    public Categoria buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public Categoria agregar(Categoria categoria) {
        categoria.setId(null);
        return repo.save(categoria);
    }

    public Categoria actualizar(Integer id, Categoria categoria) {
        if (!repo.existsById(id)) {
            return null;
        }
        categoria.setId(id);
        return repo.save(categoria);
    }

    public boolean eliminar(Integer id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        return true;
    }
}