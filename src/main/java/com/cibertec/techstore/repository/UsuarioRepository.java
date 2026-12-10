package com.cibertec.techstore.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cibertec.techstore.model.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    // Lo usará el login contra la base de datos
    Optional<Usuario> findByUsername(String username);
    List<Usuario> findByEstadoTrue();
}
