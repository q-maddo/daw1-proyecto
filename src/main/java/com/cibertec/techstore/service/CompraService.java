package com.cibertec.techstore.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cibertec.techstore.model.Compra;
import com.cibertec.techstore.model.DetalleCompra;
import com.cibertec.techstore.model.Producto;
import com.cibertec.techstore.model.Proveedor;
import com.cibertec.techstore.model.Usuario;
import com.cibertec.techstore.repository.CompraRepository;
import com.cibertec.techstore.repository.ProductoRepository;
import com.cibertec.techstore.repository.ProveedorRepository;
import com.cibertec.techstore.repository.UsuarioRepository;

@Service
public class CompraService {

    @Autowired
    private CompraRepository repo;

    @Autowired
    private ProductoRepository productoRepo;

    @Autowired
    private ProveedorRepository proveedorRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private KardexService kardexService;

    public List<Compra> listar() {
        return repo.findAllByOrderByIdDesc();
    }

    public Compra buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }

    // Si algo falla (RuntimeException) se hace ROLLBACK de todo
    @Transactional
    public Compra agregar(Compra compra, String username) {

        if (compra.getProveedor() == null || compra.getProveedor().getId() == null) {
            throw new IllegalArgumentException("Debe indicar el proveedor");
        }
        if (compra.getNumeroComprobante() == null || compra.getNumeroComprobante().isBlank()) {
            throw new IllegalArgumentException("Debe indicar el número de comprobante");
        }
        if (compra.getDetalles() == null || compra.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("La compra debe tener al menos un producto");
        }

        Proveedor proveedor = proveedorRepo.findById(compra.getProveedor().getId())
            .orElseThrow(() -> new IllegalArgumentException("El proveedor no existe"));
        Usuario usuario = usuarioRepo.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("Usuario no válido"));

        compra.setId(null);
        compra.setProveedor(proveedor);
        compra.setUsuario(usuario);
        if (compra.getFecha() == null) compra.setFecha(LocalDate.now());
        if (compra.getTipoComprobante() == null || compra.getTipoComprobante().isBlank()) {
            compra.setTipoComprobante("FACTURA");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        List<Integer> stocksAnteriores = new ArrayList<>();

        // 1) Detalles: calcular importes y SUMAR stock
        for (DetalleCompra d : compra.getDetalles()) {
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

            BigDecimal precio = d.getPrecioUnitario() != null ? d.getPrecioUnitario() : p.getPrecioCompra();
            BigDecimal sub = precio.multiply(BigDecimal.valueOf(d.getCantidad())).setScale(2, RoundingMode.HALF_UP);

            stocksAnteriores.add(p.getStock());
            p.setStock(p.getStock() + d.getCantidad());
            productoRepo.save(p);

            d.setId(null);
            d.setCompra(compra);
            d.setProducto(p);
            d.setPrecioUnitario(precio);
            d.setSubtotal(sub);
            subtotal = subtotal.add(sub);
        }

        // 2) Totales con IGV 18%
        BigDecimal igv = subtotal.multiply(new BigDecimal("0.18")).setScale(2, RoundingMode.HALF_UP);
        compra.setSubtotal(subtotal);
        compra.setIgv(igv);
        compra.setTotal(subtotal.add(igv));

        // 3) Guardar compra + detalles (cascade)
        Compra guardada = repo.save(compra);

        // 4) Kardex: una ENTRADA por cada detalle
        for (int i = 0; i < guardada.getDetalles().size(); i++) {
            DetalleCompra d = guardada.getDetalles().get(i);
            int anterior = stocksAnteriores.get(i);
            kardexService.registrar(d.getProducto(), usuario, "ENTRADA", "COMPRA",
                guardada.getNumeroComprobante(), d.getCantidad(),
                anterior, anterior + d.getCantidad(), guardada.getId(), null);
        }
        return guardada;
    }
}