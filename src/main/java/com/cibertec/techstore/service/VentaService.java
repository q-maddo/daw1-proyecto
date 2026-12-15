package com.cibertec.techstore.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.dto.ItemPedidoDTO;
import com.cibertec.techstore.dto.PaginaDTO;
import com.cibertec.techstore.dto.VentaDetalle;
import com.cibertec.techstore.dto.VentaResumen;
import com.cibertec.techstore.model.Cliente;
import com.cibertec.techstore.model.DetallePedido;
import com.cibertec.techstore.model.DetalleVenta;
import com.cibertec.techstore.model.Pedido;
import com.cibertec.techstore.model.Usuario;
import com.cibertec.techstore.model.Venta;
import com.cibertec.techstore.repository.PedidoRepository;
import com.cibertec.techstore.repository.VentaRepository;
import com.cibertec.techstore.util.Rango;
import com.cibertec.techstore.util.Validar;

@Service
public class VentaService {

    @Autowired
    private VentaRepository repo;

    @Autowired
    private PedidoRepository pedidoRepo;

    // Pestaña Ventas. "page" empieza en 1. rango: HOY, 7DIAS, 30DIAS, MES, ANIO o TODO
    public PaginaDTO<VentaResumen> listar(String texto, String rango, int page, int size) {
        int tam = Math.min(Math.max(1, size), 100);
        Page<VentaResumen> pagina = repo.buscarAdmin(Validar.busquedaPedido(texto), Rango.desde(rango),
                PageRequest.of(Math.max(1, page) - 1, tam));
        return PaginaDTO.de(pagina);
    }

    public VentaDetalle buscarPorId(Integer id) {
        Venta v = repo.findById(id).orElse(null);
        if (v == null) {
            return null;
        }
        VentaDetalle d = new VentaDetalle();
        d.setId(v.getId());
        d.setNumeroComprobante(v.getNumeroComprobante());
        d.setTipoComprobante(v.getTipoComprobante());
        d.setPedidoId(pedidoRepo.findByIdVenta(id).map(Pedido::getId).orElse(null));
        d.setCliente(nombre(v.getCliente()));
        d.setFecha(v.getFecha());
        d.setItems(v.getDetalles().stream().map(x -> new ItemPedidoDTO(
                x.getProducto().getCodigoSku(), x.getProducto().getNombre(), x.getProducto().getImagenUrl(),
                x.getCantidad(), x.getPrecioUnitario(), x.getSubtotal())).toList());
        d.setSubtotal(v.getSubtotal());
        d.setIgv(v.getIgv());
        d.setTotal(v.getTotal());
        d.setCodigoCupon(v.getCodigoCupon());
        d.setDescuento(v.getDescuento());
        return d;
    }

    // Se llama solo desde PedidoService.pagar(), dentro de su transacción.
    // Aquí NO se toca el stock ni el kardex: eso lo hace PedidoService.
    public Venta crearDesdePedido(Pedido pedido, Usuario usuario) {
        Venta v = new Venta();
        v.setCliente(pedido.getCliente());
        v.setUsuario(usuario);
        v.setTipoComprobante("BOLETA");
        v.setNumeroComprobante("B001-" + String.format("%06d", repo.count() + 1));
        v.setFecha(LocalDateTime.now());
        v.setSubtotal(pedido.getSubtotal());
        v.setIgv(pedido.getIgv());
        v.setTotal(pedido.getTotal());
        v.setIdCupon(pedido.getIdCupon());
        v.setCodigoCupon(pedido.getCodigoCupon());
        v.setDescuento(pedido.getDescuento());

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

    private String nombre(Cliente c) {
        return (c.getNombres() + " " + (c.getApellidos() == null ? "" : c.getApellidos())).trim();
    }
}