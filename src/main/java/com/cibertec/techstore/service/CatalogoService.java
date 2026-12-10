package com.cibertec.techstore.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.dto.ProductoCatalogo;
import com.cibertec.techstore.model.Producto;
import com.cibertec.techstore.repository.ProductoRepository;

@Service
public class CatalogoService {

    @Autowired
    private ProductoRepository repo;

    // Solo productos activos
    public List<ProductoCatalogo> listar() {
        return repo.findByEstadoTrue().stream().map(this::convertir).toList();
    }

    public ProductoCatalogo buscarPorId(Integer id) {
        return repo.findById(id).filter(Producto::getEstado).map(this::convertir).orElse(null);
    }

    private ProductoCatalogo convertir(Producto p) {
        return new ProductoCatalogo(p.getId(), p.getCodigoSku(), p.getNombre(),
                p.getCategoria().getNombre(), p.getDescripcion(), p.getImagenUrl(),
                p.getPrecioVenta(), p.getStock());
    }
}