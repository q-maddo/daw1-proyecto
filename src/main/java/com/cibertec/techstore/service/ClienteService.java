package com.cibertec.techstore.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cibertec.techstore.dto.ClienteRequest;
import com.cibertec.techstore.model.Cliente;
import com.cibertec.techstore.model.TipoUsuario;
import com.cibertec.techstore.model.Usuario;
import com.cibertec.techstore.repository.ClienteRepository;
import com.cibertec.techstore.repository.TipoUsuarioRepository;
import com.cibertec.techstore.repository.UsuarioRepository;
import com.cibertec.techstore.util.Validar;

import org.springframework.security.crypto.password.PasswordEncoder;


@Service
public class ClienteService {

    @Autowired
    private ClienteRepository repo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private TipoUsuarioRepository tipoUsuarioRepo;
    
    @Autowired
    private PasswordEncoder passwordEncoder;


    // vista: ACTIVOS (por defecto) o DESACTIVADOS
    public List<Cliente> listar(String vista) {
        boolean activos = !"DESACTIVADOS".equalsIgnoreCase(vista);
        return repo.findAll().stream().filter(c -> c.getEstado() == activos).toList();
    }

    public List<Cliente> buscar(String texto, String vista) {
        boolean activos = !"DESACTIVADOS".equalsIgnoreCase(vista);
        return repo.buscarPorTexto(texto).stream().filter(c -> c.getEstado() == activos).toList();
    }

    // Desactivar o reactivar. Si tiene cuenta de acceso, se activa o desactiva junto con él.
    @Transactional
    public Cliente cambiarEstado(Integer id, boolean activo) {
        Cliente c = repo.findById(id).orElse(null);
        if (c == null) {
            return null;
        }
        c.setEstado(activo);
        if (c.getUsuario() != null) {
            c.getUsuario().setEstado(activo);
        }
        return repo.save(c);
    }

    public Cliente buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public Cliente agregar(Cliente cliente) {
        cliente.setId(null);
        return repo.save(cliente);
    }

    // Alta desde el Directorio. Con crearCuenta = true crea tambien el usuario (rol CLIENTE)
    // y lo enlaza a la ficha, todo en una sola transaccion.
    @Transactional
    public Cliente agregarConCuenta(ClienteRequest req) {
        String nombres = Validar.requerido(req.getNombres(), "Los nombres");
        String apellidos = req.getApellidos() == null ? "" : req.getApellidos().trim();
        String dniRuc = Validar.documento(req.getDniRuc());
        String telefono = Validar.telefono(req.getTelefono());
        if (repo.existsByDniRuc(dniRuc)) {
            throw new IllegalArgumentException("Ya existe un cliente con ese DNI/RUC");
        }

        Usuario u = null;
        if (Boolean.TRUE.equals(req.getCrearCuenta())) {
            String username = Validar.requerido(req.getUsername(), "El usuario");
            Validar.password(req.getPassword());
            if (usuarioRepo.findByUsername(username).isPresent()) {
                throw new IllegalArgumentException("Ese nombre de usuario ya existe");
            }
            TipoUsuario tipo = tipoUsuarioRepo.findByNombre("CLIENTE")
                .orElseThrow(() -> new IllegalArgumentException("No existe el rol CLIENTE"));
            u = new Usuario();
            u.setTipoUsuario(tipo);
            u.setUsername(username);
            u.setPassword(passwordEncoder.encode(req.getPassword()));
            u.setNombreCompleto((nombres + " " + apellidos).trim());
            u.setEstado(true);
            u = usuarioRepo.save(u);
        }

        Cliente c = new Cliente();
        c.setDniRuc(dniRuc);
        c.setNombres(nombres);
        c.setApellidos(apellidos);
        c.setTelefono(telefono);
        c.setEstado(true);
        c.setUsuario(u);
        return repo.save(c);
    }

    public Cliente actualizar(Integer id, Cliente cliente) {
        Cliente actual = repo.findById(id).orElse(null);
        if (actual == null) {
            return null;
        }
        cliente.setId(id);
        // El usuario no viaja en el JSON, así que se conserva el que ya tenía
        cliente.setUsuario(actual.getUsuario());
        return repo.save(cliente);
    }

    // Soft delete: no se borra la fila, solo se marca como inactiva
    public boolean eliminar(Integer id) {
        Cliente c = repo.findById(id).orElse(null);
        if (c == null) {
            return false;
        }
        c.setEstado(false);
        
        if (c.getUsuario() != null) c.getUsuario().setEstado(false);
        
        repo.save(c);
        return true;
    }

    // Registro desde la tienda: crea el usuario (rol CLIENTE) y el cliente en una sola transacción
    @Transactional
    public Cliente registrar(Map<String, String> datos) {
        String username = Validar.requerido(texto(datos, "username"), "El usuario");
        String password = Validar.password(texto(datos, "password"));
        String nombres = Validar.requerido(texto(datos, "nombres"), "Los nombres");
        String apellidos = texto(datos, "apellidos");
        String dniRuc = Validar.documento(texto(datos, "dniRuc"));
        String telefono = Validar.telefono(texto(datos, "telefono"));

        if (username.isEmpty() || password.isEmpty() || nombres.isEmpty() || dniRuc.isEmpty()) {
            throw new IllegalArgumentException("Usuario, clave, nombres y DNI/RUC son obligatorios");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("La clave debe tener al menos 6 caracteres");
        }
        if (usuarioRepo.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Ese nombre de usuario ya existe");
        }
        if (repo.existsByDniRuc(dniRuc)) {
            throw new IllegalArgumentException("Ya existe un cliente con ese DNI/RUC");
        }

        TipoUsuario tipo = tipoUsuarioRepo.findByNombre("CLIENTE")
            .orElseThrow(() -> new IllegalArgumentException("No existe el rol CLIENTE"));

        Usuario u = new Usuario();
        u.setTipoUsuario(tipo);
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(password));
        u.setNombreCompleto((nombres + " " + apellidos).trim());
        u.setEstado(true);
        u = usuarioRepo.save(u);

        Cliente c = new Cliente();
        c.setDniRuc(dniRuc);
        c.setNombres(nombres);
        c.setApellidos(apellidos);
        c.setTelefono(telefono);
        c.setEstado(true);
        c.setUsuario(u);
        return repo.save(c);
    }

    // Lee un dato del JSON sin fallar si no viene
    private String texto(Map<String, String> datos, String clave) {
        String v = datos.get(clave);
        return v == null ? "" : v.trim();
    }
}