package com.cibertec.techstore.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cibertec.techstore.model.VistaKardex;

@Repository
public interface VistaKardexRepository extends JpaRepository<VistaKardex, Integer> {

    // Todos los filtros son opcionales: si llegan null, no se aplican
    @Query("SELECT v FROM VistaKardex v "
         + "WHERE (:sku IS NULL OR v.codigoSku = :sku) "
         + "AND (:desde IS NULL OR v.fecha >= :desde) "
         + "AND (:hasta IS NULL OR v.fecha <= :hasta) "
         + "ORDER BY v.fecha DESC, v.id DESC")
    List<VistaKardex> filtrar(@Param("sku") String sku,
                              @Param("desde") LocalDate desde,
                              @Param("hasta") LocalDate hasta);
}
