package com.cibertec.techstore.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cibertec.techstore.model.Pedido;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findAllByOrderByIdDesc();

    // "Mis pedidos": del cliente, con filtro opcional por estado y paginado (el más reciente primero)
    @Query("SELECT p FROM Pedido p WHERE p.cliente.id = :clienteId "
         + "AND (:estado IS NULL OR p.estadoPedido = :estado) ORDER BY p.id DESC")
    Page<Pedido> misPedidos(@Param("clienteId") Integer clienteId,
                            @Param("estado") String estado,
                            Pageable pageable);

    // Cuántos pedidos tiene el cliente en cada estado (para los botones de filtro)
    @Query("SELECT p.estadoPedido, COUNT(p) FROM Pedido p WHERE p.cliente.id = :clienteId "
         + "GROUP BY p.estadoPedido")
    List<Object[]> conteoPorEstado(@Param("clienteId") Integer clienteId);
}