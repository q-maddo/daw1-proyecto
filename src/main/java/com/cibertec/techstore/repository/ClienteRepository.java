package com.cibertec.techstore.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cibertec.techstore.model.Cliente;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    @Query("SELECT c FROM Cliente c WHERE LOWER(c.nombres) LIKE LOWER(CONCAT('%', :texto, '%')) "
         + "OR LOWER(c.apellidos) LIKE LOWER(CONCAT('%', :texto, '%')) "
         + "OR c.dniRuc LIKE CONCAT('%', :texto, '%')")
    List<Cliente> buscarPorTexto(@Param("texto") String texto);

    // Para saber qué cliente es el usuario que inició sesión
    Optional<Cliente> findByUsuarioUsername(String username);

    boolean existsByDniRuc(String dniRuc);
}