package com.cibertec.techstore.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cibertec.techstore.dto.ResumenCatalogo;
import com.cibertec.techstore.model.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    // Un producto se muestra en la tienda solo si él y su categoría están activos.
    // Todos los filtros son opcionales: si llegan null (o false), no se aplican.
    String CATALOGO_FILTRO =
          "WHERE p.estado = true AND p.categoria.estado = true "
        + "AND (:texto IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) "
        + "     OR LOWER(p.codigoSku) LIKE LOWER(CONCAT('%', :texto, '%'))) "
        + "AND (:categoriaId IS NULL OR p.categoria.id = :categoriaId) "
        + "AND (:precioMax IS NULL OR p.precioVenta <= :precioMax) "
        + "AND (:soloStock = false OR p.stock > 0)";

    // Unidades vendidas de un producto (para "más relevantes" y "relacionados")
    String VENDIDOS =
          "(SELECT COALESCE(SUM(dv.cantidad), 0) FROM DetalleVenta dv WHERE dv.producto = p)";

    // Existentes
    List<Producto> findByNombreContainingIgnoreCaseOrCodigoSkuContainingIgnoreCase(String nombre, String sku);

    List<Producto> findByCategoriaId(Integer idCategoria);

    List<Producto> findByEstadoTrue();

    @Query("SELECT p FROM Producto p WHERE p.stock <= p.stockMinimo AND p.estado = true")
    List<Producto> stockBajo();

    // ---------- Catálogo de la tienda ----------

    // Orden por precio: el orden llega dentro del Pageable
    @Query("SELECT p FROM Producto p " + CATALOGO_FILTRO)
    Page<Producto> buscarCatalogo(@Param("texto") String texto,
                                  @Param("categoriaId") Integer categoriaId,
                                  @Param("precioMax") BigDecimal precioMax,
                                  @Param("soloStock") boolean soloStock,
                                  Pageable pageable);

    // "Más relevantes": los más vendidos primero, luego por nombre
    @Query(value = "SELECT p FROM Producto p " + CATALOGO_FILTRO
                 + " ORDER BY " + VENDIDOS + " DESC, p.nombre",
           countQuery = "SELECT COUNT(p) FROM Producto p " + CATALOGO_FILTRO)
    Page<Producto> buscarCatalogoRelevantes(@Param("texto") String texto,
                                            @Param("categoriaId") Integer categoriaId,
                                            @Param("precioMax") BigDecimal precioMax,
                                            @Param("soloStock") boolean soloStock,
                                            Pageable pageable);

    // Totales de la cabecera de la tienda
    @Query("SELECT new com.cibertec.techstore.dto.ResumenCatalogo("
         + "COUNT(p), COALESCE(SUM(p.stock), 0L), MIN(p.precioVenta), MAX(p.precioVenta)) "
         + "FROM Producto p WHERE p.estado = true AND p.categoria.estado = true")
    ResumenCatalogo resumenCatalogo();

    // "También te puede interesar": primero los de su categoría, luego con stock, luego los más vendidos
    @Query("SELECT p FROM Producto p "
         + "WHERE p.estado = true AND p.categoria.estado = true AND p.id <> :id "
         + "ORDER BY CASE WHEN p.categoria.id = :categoriaId THEN 0 ELSE 1 END, "
         + "CASE WHEN p.stock > 0 THEN 0 ELSE 1 END, "
         + VENDIDOS + " DESC, p.nombre")
    List<Producto> relacionados(@Param("id") Integer id,
                                @Param("categoriaId") Integer categoriaId,
                                Pageable pageable);
    
    boolean existsByCodigoSku(String codigoSku);

    long countByEstadoTrue();

    @Query("SELECT COUNT(p) FROM Producto p WHERE p.estado = true AND p.stock <= p.stockMinimo")
    long contarStockBajo();

    // Lista del admin. Filtros opcionales; estado: TODOS (solo activos), ACTIVO, INACTIVO (pestaña Desactivados),
    // BAJO (en o bajo el mínimo) o AGOTADO
    @Query("SELECT p FROM Producto p WHERE "
         + "(:texto IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) "
         + "     OR LOWER(p.codigoSku) LIKE LOWER(CONCAT('%', :texto, '%'))) "
         + "AND (:categoriaId IS NULL OR p.categoria.id = :categoriaId) "
         + "AND (:proveedorId IS NULL OR p.proveedor.id = :proveedorId) "
         + "AND ((:estado = 'TODOS' AND p.estado = true) "
         + "     OR (:estado = 'ACTIVO' AND p.estado = true) "
         + "     OR (:estado = 'INACTIVO' AND p.estado = false) "
         + "     OR (:estado = 'BAJO' AND p.estado = true AND p.stock <= p.stockMinimo) "
         + "     OR (:estado = 'AGOTADO' AND p.estado = true AND p.stock = 0))")
    Page<Producto> buscarAdmin(@Param("texto") String texto,
                               @Param("categoriaId") Integer categoriaId,
                               @Param("proveedorId") Integer proveedorId,
                               @Param("estado") String estado,
                               Pageable pageable);

    // Para "Reponer ahora": los más críticos primero (los que más pasan por debajo de su mínimo)
    @Query("SELECT p FROM Producto p WHERE p.estado = true AND p.stock <= p.stockMinimo "
         + "ORDER BY (p.stock - p.stockMinimo), p.nombre")
    List<Producto> stockBajoCritico();
    
    // Productos que se ven en la tienda: él y su categoría activos
    @Query("SELECT p FROM Producto p WHERE p.estado = true AND p.categoria.estado = true")
    List<Producto> visibles();

    // Unidades vendidas por producto (para "Más relevantes")
    @Query("SELECT dv.producto.id, COALESCE(SUM(dv.cantidad), 0) FROM DetalleVenta dv GROUP BY dv.producto.id")
    List<Object[]> vendidosPorProducto();
    
}