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

    public List<Proveedor> listar(String vista) {
        boolean activos = !"DESACTIVADOS".equalsIgnoreCase(vista);
        return repo.findAll().stream().filter(p -> p.getEstado() == activos).toList();
    }

    public List<Proveedor> buscar(String texto, String vista) {
        boolean activos = !"DESACTIVADOS".equalsIgnoreCase(vista);
        return repo.findByRazonSocialContainingIgnoreCaseOrRucContaining(texto, texto)
                .stream().filter(p -> p.getEstado() == activos).toList();
    }

    public Proveedor cambiarEstado(Integer id, boolean activo) {
        Proveedor p = repo.findById(id).orElse(null);
        if (p == null) {
            return null;
        }
        p.setEstado(activo);
        return repo.save(p);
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
        Proveedor p = repo.findById(id).orElse(null);
        if (p == null) {
            return false;
        }
        p.setEstado(false);
        repo.save(p);
        return true;
    }
}