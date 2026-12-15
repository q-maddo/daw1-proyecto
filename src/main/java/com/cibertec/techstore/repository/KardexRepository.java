package com.cibertec.techstore.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cibertec.techstore.model.Kardex;

@Repository
public interface KardexRepository extends JpaRepository<Kardex, Integer> {

    // Stock que quedó después de cada movimiento del producto, en orden (mini-gráfico de la lista de productos)
    @Query("SELECT k.stockActual FROM Kardex k WHERE k.producto.id = :idProducto ORDER BY k.fecha, k.id")
    List<Integer> evolucionStock(@Param("idProducto") Integer idProducto);
}