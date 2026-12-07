package com.cibertec.techstore.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.model.Cliente;
import com.cibertec.techstore.repository.ClienteRepository;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository repo;

    public List<Cliente> listar() {
        return repo.findAll();
    }

    public List<Cliente> buscar(String texto) {
        return repo.buscarPorTexto(texto);
    }

    public Cliente buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public Cliente agregar(Cliente cliente) {
        cliente.setId(null);
        return repo.save(cliente);
    }

    public Cliente actualizar(Integer id, Cliente cliente) {
        if (!repo.existsById(id)) {
            return null;
        }
        cliente.setId(id);
        return repo.save(cliente);
    }

    public boolean eliminar(Integer id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        return true;
    }
}
