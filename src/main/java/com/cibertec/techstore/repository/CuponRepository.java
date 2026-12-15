package com.cibertec.techstore.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.cibertec.techstore.model.Cupon;

@Repository
public interface CuponRepository extends JpaRepository<Cupon, Integer> {

    Optional<Cupon> findByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCase(String codigo);

    // activo=true: pestaña principal. activo=false: pestaña Desactivados
    @Query("SELECT c FROM Cupon c WHERE c.activo = :activo "
         + "AND (:texto IS NULL OR LOWER(c.codigo) LIKE LOWER(CONCAT('%', :texto, '%'))) ORDER BY c.id DESC")
    Page<Cupon> buscar(@Param("texto") String texto, @Param("activo") boolean activo, Pageable pageable);
    
    // Cupones activos que vencen entre dos fechas (alerta "por vencer")
    List<Cupon> findByActivoTrueAndFechaFinBetween(LocalDate desde, LocalDate hasta);
}