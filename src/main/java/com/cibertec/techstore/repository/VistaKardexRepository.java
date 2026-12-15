package com.cibertec.techstore.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cibertec.techstore.model.VistaKardex;

@Repository
public interface VistaKardexRepository extends JpaRepository<VistaKardex, Integer> {

    // Filtros opcionales: si llegan null, no se aplican. El texto busca en producto, SKU y documento.
    String FILTRO =
          "FROM VistaKardex v WHERE v.fecha >= :desde "
        + "AND (:tipo IS NULL OR v.tipoMovimiento = :tipo) "
        + "AND (:origen IS NULL OR v.origen = :origen) "
        + "AND (:texto IS NULL OR LOWER(v.producto) LIKE LOWER(CONCAT('%', :texto, '%')) "
        + "  OR LOWER(v.codigoSku) LIKE LOWER(CONCAT('%', :texto, '%')) "
        + "  OR LOWER(COALESCE(v.documentoRef, '')) LIKE LOWER(CONCAT('%', :texto, '%')))";

    // Los más recientes primero
    @Query(value = "SELECT v " + FILTRO + " ORDER BY v.fecha DESC, v.id DESC",
           countQuery = "SELECT COUNT(v) " + FILTRO)
    Page<VistaKardex> buscar(@Param("texto") String texto,
                             @Param("desde") LocalDateTime desde,
                             @Param("tipo") String tipo,
                             @Param("origen") String origen,
                             Pageable pageable);

    // Unidades por tipo de movimiento de todo lo filtrado (para entradas, salidas y neto)
    @Query("SELECT v.tipoMovimiento, COALESCE(SUM(v.cantidad), 0L) " + FILTRO + " GROUP BY v.tipoMovimiento")
    List<Object[]> totales(@Param("texto") String texto,
                           @Param("desde") LocalDateTime desde,
                           @Param("tipo") String tipo,
                           @Param("origen") String origen);
}