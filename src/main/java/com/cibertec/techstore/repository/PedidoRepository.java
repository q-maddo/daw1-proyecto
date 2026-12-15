package com.cibertec.techstore.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cibertec.techstore.model.Pedido;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    // Filtros del admin (todos opcionales menos la fecha): estado, texto (N°, cliente o boleta) y desde
    String ADMIN_FILTRO =
          "FROM Pedido p LEFT JOIN Venta v ON p.idVenta = v.id "
        + "WHERE (:estado IS NULL OR p.estadoPedido = :estado) AND p.fecha >= :desde AND p.fecha < :hasta "
        + "AND (:texto IS NULL OR CAST(p.id AS string) LIKE CONCAT('%', :texto, '%') "
        + "  OR LOWER(CONCAT(p.cliente.nombres, ' ', COALESCE(p.cliente.apellidos, ''))) LIKE LOWER(CONCAT('%', :texto, '%')) "
        + "  OR LOWER(COALESCE(v.numeroComprobante, '')) LIKE LOWER(CONCAT('%', :texto, '%')))";

    List<Pedido> findAllByOrderByIdDesc();

    // Pedido que originó una venta
    Optional<Pedido> findByIdVenta(Integer idVenta);

    // "Mis pedidos": del cliente, con filtro opcional por estado y paginado (el más reciente primero)
    @Query("SELECT p FROM Pedido p WHERE p.cliente.id = :clienteId "
         + "AND (:estado IS NULL OR p.estadoPedido = :estado) ORDER BY p.id DESC")
    Page<Pedido> misPedidos(@Param("clienteId") Integer clienteId,
                            @Param("estado") String estado,
                            Pageable pageable);

    // Cuántos pedidos tiene el cliente en cada estado
    @Query("SELECT p.estadoPedido, COUNT(p) FROM Pedido p WHERE p.cliente.id = :clienteId "
         + "GROUP BY p.estadoPedido")
    List<Object[]> conteoPorEstado(@Param("clienteId") Integer clienteId);

    // ---------- ADMIN ----------

    @Query(value = "SELECT p " + ADMIN_FILTRO + " ORDER BY p.id DESC",
           countQuery = "SELECT COUNT(p) " + ADMIN_FILTRO)
    Page<Pedido> buscarAdmin(@Param("estado") String estado,
            @Param("texto") String texto,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            Pageable pageable);

    // Conteo de todos los pedidos por estado (las tarjetas del pipeline)
    @Query("SELECT p.estadoPedido, COUNT(p) FROM Pedido p GROUP BY p.estadoPedido")
    List<Object[]> conteoGlobalPorEstado();
    
    
    @Query("SELECT p.idVenta, p.id, p.metodoPago FROM Pedido p WHERE p.idVenta IS NOT NULL")
    List<Object[]> pedidoPorVenta();
}