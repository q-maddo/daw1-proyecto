package com.cibertec.techstore.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.model.DetalleVenta;
import com.cibertec.techstore.model.DetallePedido;
import com.cibertec.techstore.model.Pedido;
import com.cibertec.techstore.model.Usuario;
import com.cibertec.techstore.model.Venta;
import com.cibertec.techstore.repository.VentaRepository;

@Service
public class VentaService {

    @Autowired
    private VentaRepository repo;

    public List<Venta> listar() {
        return repo.findAllByOrderByIdDesc();
    }

    public Venta buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }

    // Se llama solo desde PedidoService.pagar(), dentro de su transacción.
    // Aquí NO se toca el stock ni el kardex: eso lo hace PedidoService.
    public Venta crearDesdePedido(Pedido pedido, Usuario usuario) {
        Venta v = new Venta();
        v.setCliente(pedido.getCliente());
        v.setUsuario(usuario);
        v.setTipoComprobante("BOLETA");
        v.setNumeroComprobante("B001-" + String.format("%04d", repo.count() + 1));
        v.setFecha(LocalDate.now());
        v.setSubtotal(pedido.getSubtotal());
        v.setIgv(pedido.getIgv());
        v.setTotal(pedido.getTotal());

        for (DetallePedido dp : pedido.getDetalles()) {
            DetalleVenta dv = new DetalleVenta();
            dv.setVenta(v);
            dv.setProducto(dp.getProducto());
            dv.setCantidad(dp.getCantidad());
            dv.setPrecioUnitario(dp.getPrecioUnitario());
            dv.setSubtotal(dp.getSubtotal());
            v.getDetalles().add(dv);
        }
        return repo.save(v);
    }
}