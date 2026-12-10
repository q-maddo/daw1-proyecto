package com.cibertec.techstore.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cibertec.techstore.model.Cliente;
import com.cibertec.techstore.model.DetallePedido;
import com.cibertec.techstore.model.Pedido;
import com.cibertec.techstore.model.Producto;
import com.cibertec.techstore.model.Usuario;
import com.cibertec.techstore.model.Venta;
import com.cibertec.techstore.repository.ClienteRepository;
import com.cibertec.techstore.repository.PedidoRepository;
import com.cibertec.techstore.repository.ProductoRepository;
import com.cibertec.techstore.repository.UsuarioRepository;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository repo;

    @Autowired
    private ProductoRepository productoRepo;

    @Autowired
    private ClienteRepository clienteRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private VentaService ventaService;

    @Autowired
    private KardexService kardexService;

    // ADMIN: todos los pedidos
    public List<Pedido> listar() {
        return repo.findAllByOrderByIdDesc();
    }

    // CLIENTE: solo los suyos
    public List<Pedido> misPedidos(String username) {
        return repo.findByClienteIdOrderByIdDesc(clienteDe(username).getId());
    }

    // Devuelve null si no existe o si es de otro cliente
    public Pedido buscarPorId(Integer id, String username, boolean esAdmin) {
        Pedido p = repo.findById(id).orElse(null);
        if (p == null) {
            return null;
        }
        if (!esAdmin && !p.getCliente().getId().equals(clienteDe(username).getId())) {
            return null;
        }
        return p;
    }

    // "Finalizar compra": guarda el pedido PENDIENTE. Todavía NO mueve el stock.
    @Transactional
    public Pedido crear(Pedido pedido, String username) {
        Cliente cliente = clienteDe(username);

        if (pedido.getMetodoPago() == null || pedido.getMetodoPago().isBlank()) {
            throw new IllegalArgumentException("Debe elegir un método de pago");
        }
        if (pedido.getDireccionEnvio() == null || pedido.getDireccionEnvio().isBlank()) {
            throw new IllegalArgumentException("Debe indicar la dirección de envío");
        }
        if (pedido.getDetalles() == null || pedido.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío");
        }

        pedido.setId(null);
        pedido.setCliente(cliente);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstadoPedido("PENDIENTE");
        pedido.setIdVenta(null);

        BigDecimal subtotal = BigDecimal.ZERO;
        for (DetallePedido d : pedido.getDetalles()) {
            if (d.getProducto() == null || d.getProducto().getId() == null) {
                throw new IllegalArgumentException("Un producto del carrito no es válido");
            }
            if (d.getCantidad() == null || d.getCantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
            }
            Producto p = productoRepo.findById(d.getProducto().getId())
                .orElseThrow(() -> new IllegalArgumentException("El producto no existe"));
            if (!p.getEstado()) {
                throw new IllegalArgumentException("El producto " + p.getNombre() + " ya no está disponible");
            }
            if (p.getStock() < d.getCantidad()) {
                throw new IllegalArgumentException("Stock insuficiente de " + p.getNombre()
                    + ". Disponible: " + p.getStock());
            }

            // El precio lo pone el servidor, nunca lo que mande el navegador
            BigDecimal precio = p.getPrecioVenta();
            BigDecimal sub = precio.multiply(BigDecimal.valueOf(d.getCantidad())).setScale(2, RoundingMode.HALF_UP);

            d.setId(null);
            d.setPedido(pedido);
            d.setProducto(p);
            d.setPrecioUnitario(precio);
            d.setSubtotal(sub);
            subtotal = subtotal.add(sub);
        }

        BigDecimal igv = subtotal.multiply(new BigDecimal("0.18")).setScale(2, RoundingMode.HALF_UP);
        pedido.setSubtotal(subtotal);
        pedido.setIgv(igv);
        pedido.setTotal(subtotal.add(igv));
        return repo.save(pedido);
    }

    // Pago simulado: aquí recién se crea la venta, se descuenta el stock y se escribe el kardex.
    // Todo va en una transacción: si algo falla, no queda nada a medias.
    @Transactional
    public Pedido pagar(Integer id, String username) {
        Pedido pedido = obtener(id, username, false);
        if (!"PENDIENTE".equals(pedido.getEstadoPedido())) {
            throw new IllegalArgumentException("Solo se pueden pagar pedidos pendientes");
        }
        Usuario usuario = usuarioRepo.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("Usuario no válido"));

        // El stock pudo bajar desde que se hizo el pedido, se vuelve a validar
        for (DetallePedido d : pedido.getDetalles()) {
            Producto p = d.getProducto();
            if (p.getStock() < d.getCantidad()) {
                throw new IllegalArgumentException("Stock insuficiente de " + p.getNombre()
                    + ". Disponible: " + p.getStock());
            }
        }

        Venta venta = ventaService.crearDesdePedido(pedido, usuario);

        for (DetallePedido d : pedido.getDetalles()) {
            Producto p = d.getProducto();
            int anterior = p.getStock();
            p.setStock(anterior - d.getCantidad());
            productoRepo.save(p);
            kardexService.registrar(p, usuario, "SALIDA", "VENTA",
                venta.getNumeroComprobante(), d.getCantidad(),
                anterior, anterior - d.getCantidad(), null, venta.getId());
        }

        pedido.setEstadoPedido("PAGADO");
        pedido.setIdVenta(venta.getId());
        return repo.save(pedido);
    }

    // Solo se cancela si sigue PENDIENTE (aún no se descontó stock)
    @Transactional
    public Pedido cancelar(Integer id, String username, boolean esAdmin) {
        Pedido pedido = obtener(id, username, esAdmin);
        if (!"PENDIENTE".equals(pedido.getEstadoPedido())) {
            throw new IllegalArgumentException("Solo se pueden cancelar pedidos pendientes");
        }
        pedido.setEstadoPedido("CANCELADO");
        return repo.save(pedido);
    }

    // ADMIN: marca el pedido pagado como entregado
    @Transactional
    public Pedido entregar(Integer id) {
        Pedido pedido = repo.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("El pedido no existe"));
        if (!"PAGADO".equals(pedido.getEstadoPedido())) {
            throw new IllegalArgumentException("Solo se entregan pedidos pagados");
        }
        pedido.setEstadoPedido("ENTREGADO");
        return repo.save(pedido);
    }

    // Busca el pedido o lanza error si no existe o no es del cliente
    private Pedido obtener(Integer id, String username, boolean esAdmin) {
        Pedido p = buscarPorId(id, username, esAdmin);
        if (p == null) {
            throw new IllegalArgumentException("El pedido no existe");
        }
        return p;
    }

    private Cliente clienteDe(String username) {
        return clienteRepo.findByUsuarioUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("Tu usuario no tiene un cliente asociado"));
    }
}