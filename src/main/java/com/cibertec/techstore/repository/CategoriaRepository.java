package com.cibertec.techstore.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.cibertec.techstore.dto.CategoriaCatalogo;
import com.cibertec.techstore.model.Categoria;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    List<Categoria> findByEstadoTrue();

    // Categorías activas con la cantidad de productos activos que tienen
    @Query("SELECT new com.cibertec.techstore.dto.CategoriaCatalogo(c.id, c.nombre, COUNT(p)) "
         + "FROM Categoria c LEFT JOIN Producto p ON p.categoria = c AND p.estado = true "
         + "WHERE c.estado = true GROUP BY c.id, c.nombre ORDER BY c.nombre")
    List<CategoriaCatalogo> categoriasConConteo();
}