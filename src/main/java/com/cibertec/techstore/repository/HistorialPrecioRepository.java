package com.cibertec.techstore.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cibertec.techstore.model.HistorialPrecio;

@Repository
public interface HistorialPrecioRepository extends JpaRepository<HistorialPrecio, Integer> {

    // Cambios de precio de un producto, el más reciente primero
    List<HistorialPrecio> findByProductoIdOrderByFechaDescIdDesc(Integer idProducto);
}