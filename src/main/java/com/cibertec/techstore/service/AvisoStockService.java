package com.cibertec.techstore.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cibertec.techstore.dto.AvisoDTO;
import com.cibertec.techstore.model.AvisoStock;
import com.cibertec.techstore.model.Cliente;
import com.cibertec.techstore.model.Producto;
import com.cibertec.techstore.repository.AvisoStockRepository;
import com.cibertec.techstore.repository.ClienteRepository;
import com.cibertec.techstore.repository.ProductoRepository;

@Service
public class AvisoStockService {

    @Autowired
    private AvisoStockRepository repo;

    @Autowired
    private ProductoRepository productoRepo;

    @Autowired
    private ClienteRepository clienteRepo;

    // "Avísame cuando vuelva": solo si el producto está visible y agotado, y sin aviso pendiente
    @Transactional
    public AvisoDTO crear(String username, Integer productoId) {
        Cliente cliente = clienteDe(username);
        Producto p = productoRepo.findById(productoId)
            .filter(x -> x.getEstado() && x.getCategoria().getEstado())
            .orElseThrow(() -> new IllegalArgumentException("El producto no está disponible"));
        if (p.getStock() > 0) {
            throw new IllegalArgumentException("Este producto ya tiene stock disponible");
        }
        if (repo.existsByClienteIdAndProductoIdAndNotificadoFalse(cliente.getId(), p.getId())) {
            throw new IllegalArgumentException("Ya te avisaremos cuando vuelva " + p.getNombre());
        }
        AvisoStock a = new AvisoStock();
        a.setCliente(cliente);
        a.setProducto(p);
        a.setFecha(LocalDateTime.now());
        a.setNotificado(false);
        return dto(repo.save(a));
    }

    // Campana del cliente: sus avisos, los notificados primero visibles en el front
    public List<AvisoDTO> misAvisos(String username) {
        return repo.findByClienteIdOrderByFechaDesc(clienteDe(username).getId()).stream().map(this::dto).toList();
    }

    // Lo llama CompraService al subir el stock: marca como notificados los avisos pendientes del producto
    @Transactional
    public void notificar(Producto p) {
        if (p.getStock() <= 0) {
            return;
        }
        List<AvisoStock> pendientes = repo.findByProductoIdAndNotificadoFalse(p.getId());
        for (AvisoStock a : pendientes) {
            a.setNotificado(true);
            a.setFechaNotificado(LocalDateTime.now());
        }
        repo.saveAll(pendientes);
    }

    private Cliente clienteDe(String username) {
        return clienteRepo.findByUsuarioUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("Tu usuario no tiene un cliente asociado"));
    }

    private AvisoDTO dto(AvisoStock a) {
        Producto p = a.getProducto();
        return new AvisoDTO(a.getId(), p.getId(), p.getCodigoSku(), p.getNombre(), p.getImagenUrl(),
                p.getStock(), a.getFecha(), a.getNotificado(), a.getFechaNotificado());
    }
}