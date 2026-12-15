package com.cibertec.techstore.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cibertec.techstore.model.AvisoStock;

@Repository
public interface AvisoStockRepository extends JpaRepository<AvisoStock, Integer> {

    List<AvisoStock> findByClienteIdOrderByFechaDesc(Integer idCliente);

    boolean existsByClienteIdAndProductoIdAndNotificadoFalse(Integer idCliente, Integer idProducto);

    List<AvisoStock> findByProductoIdAndNotificadoFalse(Integer idProducto);
}