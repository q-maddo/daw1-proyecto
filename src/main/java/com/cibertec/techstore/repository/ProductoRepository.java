package com.cibertec.techstore.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.cibertec.techstore.model.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    List<Producto> findByNombreContainingIgnoreCaseOrCodigoSkuContainingIgnoreCase(String nombre, String sku);

    List<Producto> findByCategoriaId(Integer idCategoria);

    // Solo productos activos: lo usa el catálogo de la tienda
    List<Producto> findByEstadoTrue();

    // Productos con stock por debajo o igual al mínimo
    @Query("SELECT p FROM Producto p WHERE p.stock <= p.stockMinimo AND p.estado = true")
    List<Producto> stockBajo();
}