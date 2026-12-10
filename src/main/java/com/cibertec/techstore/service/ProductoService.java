package com.cibertec.techstore.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.model.Producto;
import com.cibertec.techstore.repository.ProductoRepository;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository repo;

    public List<Producto> listar() {
        return repo.findByEstadoTrue();
    }
    
    public List<Producto> buscar(String texto) {
        return repo.findByNombreContainingIgnoreCaseOrCodigoSkuContainingIgnoreCase(texto, texto)
                .stream().filter(Producto::getEstado).toList();
    }

    public List<Producto> porCategoria(Integer idCategoria) {
        return repo.findByCategoriaId(idCategoria)
                .stream().filter(Producto::getEstado).toList();
    }

    public List<Producto> stockBajo() {
        return repo.stockBajo();
    }

    public Producto buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public Producto agregar(Producto producto) {
        producto.setId(null);
        return repo.save(producto);
    }

    public Producto actualizar(Integer id, Producto producto) {
        if (!repo.existsById(id)) {
            return null;
        }
        producto.setId(id);
        return repo.save(producto);
    }

    public boolean eliminar(Integer id) {
        Producto p = repo.findById(id).orElse(null);
        if (p == null) {
            return false;
        }
        p.setEstado(false);
        repo.save(p);
        return true;
    }
}