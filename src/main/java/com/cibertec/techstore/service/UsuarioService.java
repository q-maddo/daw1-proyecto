package com.cibertec.techstore.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.model.Usuario;
import com.cibertec.techstore.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository repo;
    
    @Autowired
    private PasswordEncoder passwordEncoder;


    public List<Usuario> listar() {
        return repo.findByEstadoTrue();
    }

    public Usuario buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public Usuario agregar(Usuario usuario) {
        usuario.setId(null);
        if (usuario.getEstado() == null) {
            usuario.setEstado(true);
        }
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        return repo.save(usuario);
    }



    public Usuario actualizar(Integer id, Usuario usuario) {
        Usuario actual = repo.findById(id).orElse(null);
        if (actual == null) {
            return null;
        }
        usuario.setId(id);
        usuario.setUltimoAcceso(actual.getUltimoAcceso());
        // Si no se envía clave nueva, se conserva la que ya tenía
        if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
            usuario.setPassword(actual.getPassword());
        } else {
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }

        return repo.save(usuario);
    }

    public boolean eliminar(Integer id) {
        Usuario u = repo.findById(id).orElse(null);
        if (u == null) {
            return false;
        }
        u.setEstado(false);
        repo.save(u);
        return true;
    }
    
    // Se llama una vez al iniciar sesión (GET /api/auth/me)
    public Usuario registrarAcceso(String username) {
        Usuario u = repo.findByUsername(username).orElse(null);
        if (u != null) {
            u.setUltimoAcceso(LocalDateTime.now());
            repo.save(u);
        }
        return u;
    }
}
