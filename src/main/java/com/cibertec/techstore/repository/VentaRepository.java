package com.cibertec.techstore.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cibertec.techstore.dto.VentaResumen;
import com.cibertec.techstore.model.Venta;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Integer> {

    String FILTRO =
          "FROM Venta v JOIN v.cliente c LEFT JOIN Pedido p ON p.idVenta = v.id "
        + "WHERE v.fecha >= :desde "
        + "AND (:texto IS NULL OR LOWER(v.numeroComprobante) LIKE LOWER(CONCAT('%', :texto, '%')) "
        + "  OR LOWER(CONCAT(c.nombres, ' ', COALESCE(c.apellidos, ''))) LIKE LOWER(CONCAT('%', :texto, '%')) "
        + "  OR CAST(p.id AS string) LIKE CONCAT('%', :texto, '%'))";

    List<Venta> findAllByOrderByIdDesc();

    // Pestaña Ventas: busca por comprobante, cliente o N° de pedido
    @Query(value = "SELECT new com.cibertec.techstore.dto.VentaResumen("
                 + "v.id, v.numeroComprobante, v.tipoComprobante, p.id, "
                 + "TRIM(CONCAT(c.nombres, ' ', COALESCE(c.apellidos, ''))), "
                 + "v.fecha, v.subtotal, v.igv, v.total) " + FILTRO + " ORDER BY v.id DESC",
           countQuery = "SELECT COUNT(v) " + FILTRO)
    Page<VentaResumen> buscarAdmin(@Param("texto") String texto,
                                   @Param("desde") LocalDateTime desde,
                                   Pageable pageable);
    
    long countByIdCupon(Integer idCupon);

    @Query("SELECT COALESCE(SUM(v.descuento), 0) FROM Venta v WHERE v.idCupon = :id")
    BigDecimal descuentoOtorgado(@Param("id") Integer id);

    @Query("SELECT COALESCE(SUM(v.subtotal), 0) FROM Venta v WHERE v.idCupon = :id")
    BigDecimal gravadaPorCupon(@Param("id") Integer id);

    @Query("SELECT COALESCE(SUM(dv.cantidad * dv.producto.precioCompra), 0) FROM DetalleVenta dv WHERE dv.venta.idCupon = :id")
    BigDecimal costoPorCupon(@Param("id") Integer id);
    
    // Boletas del período (Reportes)
    List<Venta> findByFechaGreaterThanEqualAndFechaLessThanOrderByFechaDesc(LocalDateTime desde, LocalDateTime hasta);
}