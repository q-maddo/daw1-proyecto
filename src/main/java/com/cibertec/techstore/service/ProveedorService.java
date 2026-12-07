package com.cibertec.techstore.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.model.Proveedor;
import com.cibertec.techstore.repository.ProveedorRepository;

@Service
public class ProveedorService {

    @Autowired
    private ProveedorRepository repo;

    public List<Proveedor> listar() {
        return repo.findAll();
    }

    public List<Proveedor> buscar(String texto) {
        return repo.findByRazonSocialContainingIgnoreCaseOrRucContaining(texto, texto);
    }

    public Proveedor buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public Proveedor agregar(Proveedor proveedor) {
        proveedor.setId(null);
        return repo.save(proveedor);
    }

    public Proveedor actualizar(Integer id, Proveedor proveedor) {
        if (!repo.existsById(id)) {
            return null;
        }
        proveedor.setId(id);
        return repo.save(proveedor);
    }

    public boolean eliminar(Integer id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        return true;
    }
}