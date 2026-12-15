package com.cibertec.techstore.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.model.Usuario;
import com.cibertec.techstore.repository.TipoUsuarioRepository;
import com.cibertec.techstore.repository.UsuarioRepository;
import com.cibertec.techstore.util.Validar;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository repo;

    @Autowired
    private TipoUsuarioRepository tipoRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // vista: ACTIVOS (por defecto) o DESACTIVADOS
    public List<Usuario> listar(String vista) {
        boolean activos = !"DESACTIVADOS".equalsIgnoreCase(vista);
        return repo.findAll().stream().filter(u -> u.getEstado() == activos).toList();
    }

    public Usuario buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }

    // Desde el Directorio solo se crean ADMIN (los clientes nacen con su ficha de cliente).
    // El tipo que venga en el JSON se ignora. Usuario, nombre completo y clave son obligatorios.
    public Usuario agregar(Usuario usuario) {
        String username = Validar.requerido(usuario.getUsername(), "El usuario");
        String nombre = Validar.requerido(usuario.getNombreCompleto(), "El nombre completo");
        Validar.password(usuario.getPassword());
        if (repo.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Ese nombre de usuario ya existe");
        }
        usuario.setId(null);
        usuario.setUsername(username);
        usuario.setNombreCompleto(nombre);
        usuario.setTipoUsuario(tipoRepo.findByNombre("ADMIN")
            .orElseThrow(() -> new IllegalArgumentException("No existe el rol ADMIN")));
        usuario.setEstado(true);
        usuario.setUltimoAcceso(null);
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        return repo.save(usuario);
    }

    // El tipo de usuario es de solo lectura: siempre se conserva el que ya tenía.
    // El estado tampoco se cambia aquí, solo con cambiarEstado.
    public Usuario actualizar(Integer id, Usuario usuario) {
        Usuario actual = repo.findById(id).orElse(null);
        if (actual == null) {
            return null;
        }
        String username = Validar.requerido(usuario.getUsername(), "El usuario");
        String nombre = Validar.requerido(usuario.getNombreCompleto(), "El nombre completo");
        repo.findByUsername(username).filter(x -> !x.getId().equals(id)).ifPresent(x -> {
            throw new IllegalArgumentException("Ese nombre de usuario ya existe");
        });

        usuario.setId(id);
        usuario.setUsername(username);
        usuario.setNombreCompleto(nombre);
        usuario.setTipoUsuario(actual.getTipoUsuario());
        usuario.setEstado(actual.getEstado());
        usuario.setUltimoAcceso(actual.getUltimoAcceso());
        // Si no se envía clave nueva, se conserva la que ya tenía
        if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
            usuario.setPassword(actual.getPassword());
        } else {
            Validar.password(usuario.getPassword());
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }
        return repo.save(usuario);
    }

    // Desactivar o reactivar. Nadie puede desactivarse a sí mismo.
    public Usuario cambiarEstado(Integer id, boolean activo, String usernameActual) {
        Usuario u = repo.findById(id).orElse(null);
        if (u == null) {
            return null;
        }
        if (!activo && u.getUsername().equals(usernameActual)) {
            throw new IllegalArgumentException("No puedes desactivar tu propio usuario");
        }
        u.setEstado(activo);
        return repo.save(u);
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