package com.cibertec.techstore.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cibertec.techstore.model.Cliente;
import com.cibertec.techstore.model.DetalleVenta;
import com.cibertec.techstore.model.Producto;
import com.cibertec.techstore.model.Usuario;
import com.cibertec.techstore.model.Venta;
import com.cibertec.techstore.repository.ClienteRepository;
import com.cibertec.techstore.repository.ProductoRepository;
import com.cibertec.techstore.repository.UsuarioRepository;
import com.cibertec.techstore.repository.VentaRepository;

@Service
public class VentaService {

    @Autowired
    private VentaRepository repo;

    @Autowired
    private ProductoRepository productoRepo;

    @Autowired
    private ClienteRepository clienteRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private KardexService kardexService;

    public List<Venta> listar() {
        return repo.findAllByOrderByIdDesc();
    }

    public Venta buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }

    @Transactional
    public Venta agregar(Venta venta, String username) {

        if (venta.getCliente() == null || venta.getCliente().getId() == null) {
            throw new IllegalArgumentException("Debe indicar el cliente");
        }
        if (venta.getNumeroComprobante() == null || venta.getNumeroComprobante().isBlank()) {
            throw new IllegalArgumentException("Debe indicar el número de comprobante");
        }
        if (venta.getDetalles() == null || venta.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("La venta debe tener al menos un producto");
        }

        Cliente cliente = clienteRepo.findById(venta.getCliente().getId())
            .orElseThrow(() -> new IllegalArgumentException("El cliente no existe"));
        Usuario usuario = usuarioRepo.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("Usuario no válido"));

        venta.setId(null);
        venta.setCliente(cliente);
        venta.setUsuario(usuario);
        if (venta.getFecha() == null) venta.setFecha(LocalDate.now());
        if (venta.getTipoComprobante() == null || venta.getTipoComprobante().isBlank()) {
            venta.setTipoComprobante("BOLETA");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        List<Integer> stocksAnteriores = new ArrayList<>();

        for (DetalleVenta d : venta.getDetalles()) {
            if (d.getProducto() == null || d.getProducto().getId() == null) {
                throw new IllegalArgumentException("Un detalle no tiene producto");
            }
            if (d.getCantidad() == null || d.getCantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
            }
            Producto p = productoRepo.findById(d.getProducto().getId())
                .orElseThrow(() -> new IllegalArgumentException("El producto no existe"));
            if (!p.getEstado()) {
                throw new IllegalArgumentException("El producto " + p.getNombre() + " está inactivo");
            }
            // Validar stock antes de restar
            if (p.getStock() < d.getCantidad()) {
                throw new IllegalArgumentException("Stock insuficiente de " + p.getNombre()
                    + ". Disponible: " + p.getStock());
            }

            BigDecimal precio = d.getPrecioUnitario() != null ? d.getPrecioUnitario() : p.getPrecioVenta();
            BigDecimal sub = precio.multiply(BigDecimal.valueOf(d.getCantidad())).setScale(2, RoundingMode.HALF_UP);

            stocksAnteriores.add(p.getStock());
            p.setStock(p.getStock() - d.getCantidad());
            productoRepo.save(p);

            d.setId(null);
            d.setVenta(venta);
            d.setProducto(p);
            d.setPrecioUnitario(precio);
            d.setSubtotal(sub);
            subtotal = subtotal.add(sub);
        }

        BigDecimal igv = subtotal.multiply(new BigDecimal("0.18")).setScale(2, RoundingMode.HALF_UP);
        venta.setSubtotal(subtotal);
        venta.setIgv(igv);
        venta.setTotal(subtotal.add(igv));

        Venta guardada = repo.save(venta);

        for (int i = 0; i < guardada.getDetalles().size(); i++) {
            DetalleVenta d = guardada.getDetalles().get(i);
            int anterior = stocksAnteriores.get(i);
            kardexService.registrar(d.getProducto(), usuario, "SALIDA", "VENTA",
                guardada.getNumeroComprobante(), d.getCantidad(),
                anterior, anterior - d.getCantidad(), null, guardada.getId());
        }
        return guardada;
    }
}