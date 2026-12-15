package com.cibertec.techstore.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cibertec.techstore.dto.CompraResumen;
import com.cibertec.techstore.model.Compra;

@Repository
public interface CompraRepository extends JpaRepository<Compra, Integer> {

    String FILTRO =
          "FROM Compra c JOIN c.proveedor p "
        + "WHERE (:texto IS NULL OR LOWER(c.numeroComprobante) LIKE LOWER(CONCAT('%', :texto, '%')) "
        + "  OR LOWER(p.razonSocial) LIKE LOWER(CONCAT('%', :texto, '%')))";

    List<Compra> findAllByOrderByIdDesc();

    Optional<Compra> findByNumeroComprobante(String numeroComprobante);

    // Historial: busca por N° de factura o proveedor
    @Query(value = "SELECT new com.cibertec.techstore.dto.CompraResumen("
                 + "c.id, c.numeroComprobante, p.razonSocial, c.fecha, c.total) "
                 + FILTRO + " ORDER BY c.id DESC",
           countQuery = "SELECT COUNT(c) " + FILTRO)
    Page<CompraResumen> buscar(@Param("texto") String texto, Pageable pageable);
}