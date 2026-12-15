package com.cibertec.techstore.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cibertec.techstore.dto.CarritoCalculo;
import com.cibertec.techstore.dto.CarritoItem;
import com.cibertec.techstore.dto.ItemPedidoDTO;
import com.cibertec.techstore.dto.LineaCarrito;
import com.cibertec.techstore.dto.PaginaConConteos;
import com.cibertec.techstore.dto.PaginaDTO;
import com.cibertec.techstore.dto.PedidoDetalle;
import com.cibertec.techstore.dto.PedidoRequest;
import com.cibertec.techstore.dto.PedidoResumen;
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
import com.cibertec.techstore.repository.VentaRepository;
import com.cibertec.techstore.util.Calculo;
import com.cibertec.techstore.util.Validar;
import com.cibertec.techstore.util.Rango;

@Service
public class PedidoService {

    private static final List<String> ESTADOS = List.of("PENDIENTE", "PAGADO", "ENTREGADO", "CANCELADO");
    private static final List<String> METODOS = List.of("TARJETA", "YAPE", "EFECTIVO");

    @Autowired
    private PedidoRepository repo;

    @Autowired
    private ProductoRepository productoRepo;

    @Autowired
    private ClienteRepository clienteRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private VentaRepository ventaRepo;

    @Autowired
    private VentaService ventaService;

    @Autowired
    private KardexService kardexService;
    
    @Autowired
    private CuponService cuponService;

    // ================= CARRITO =================

    public CarritoCalculo calcular(List<CarritoItem> items, String cupon) {
        List<LineaCarrito> lineas = new ArrayList<>();
        List<CuponService.Linea> lins = new ArrayList<>();
        List<String> avisos = new ArrayList<>();
        BigDecimal bruto = BigDecimal.ZERO;

        for (Map.Entry<Integer, Integer> e : juntar(items).entrySet()) {
            Producto p = productoRepo.findById(e.getKey()).filter(this::visible).orElse(null);
            if (p == null) {
                avisos.add("Un producto del carrito ya no está disponible");
                continue;
            }
            int cantidad = Math.min(e.getValue(), p.getStock());
            if (p.getStock() == 0) {
                avisos.add(p.getNombre() + " está agotado");
            } else if (cantidad < e.getValue()) {
                avisos.add("De " + p.getNombre() + " solo hay " + p.getStock() + " unidades");
            }
            BigDecimal sub = p.getPrecioVenta().multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
            lineas.add(new LineaCarrito(p.getId(), p.getCodigoSku(), p.getNombre(),
                    p.getCategoria().getNombre(), p.getImagenUrl(), p.getStock(),
                    Calculo.estadoStock(p.getStock(), p.getStockMinimo()),
                    cantidad, p.getPrecioVenta(), sub));
            lins.add(new CuponService.Linea(p, sub, cantidad));
            bruto = bruto.add(sub);
        }

        BigDecimal desc = BigDecimal.ZERO;
        String codigo = null;
        String errorCupon = null;
        if (cupon != null && !cupon.isBlank()) {
            try {
                CuponService.Aplicado a = cuponService.evaluar(cupon, lins);
                desc = a.descuento();
                codigo = a.cupon().getCodigo();
            } catch (IllegalArgumentException ex) {
                errorCupon = ex.getMessage();
            }
        }
        BigDecimal gravada = bruto.subtract(desc);
        BigDecimal igv = Calculo.igv(gravada);
        return new CarritoCalculo(lineas, gravada, igv, gravada.add(igv), avisos, bruto, desc, codigo, errorCupon);
    }

    // ================= CONSULTAS =================

    // CLIENTE: sus pedidos. estado = null o "TODOS" trae todos. "page" empieza en 1.
    public PaginaConConteos<PedidoResumen> misPedidos(String username, String estado, int page, int size) {
        Cliente cliente = clienteDe(username);
        int tam = Math.min(Math.max(1, size), 50);
        Page<Pedido> pagina = repo.misPedidos(cliente.getId(), estadoFiltro(estado),
                PageRequest.of(Math.max(1, page) - 1, tam));
        return new PaginaConConteos<>(PaginaDTO.de(pagina.map(this::resumen)),
                armarConteos(repo.conteoPorEstado(cliente.getId())));
    }

    // Devuelve null si no existe o si es de otro cliente
    public PedidoDetalle buscarPorId(Integer id, String username, boolean esAdmin) {
        Pedido p = repo.findById(id).orElse(null);
        if (p == null) {
            return null;
        }
        if (!esAdmin && !p.getCliente().getId().equals(clienteDe(username).getId())) {
            return null;
        }
        return detalle(p);
    }

    // ADMIN: todos los pedidos, con filtros. Los conteos del pipeline son siempre de todos los pedidos.
    // texto busca por N° de pedido (acepta "PED-1002"), nombre del cliente o N° de boleta.
    public PaginaConConteos<PedidoResumen> listarAdmin(String estado, String texto, String rango,
                                                       int page, int size) {
        int tam = Math.min(Math.max(1, size), 100);
        Page<Pedido> pagina = repo.buscarAdmin(estadoFiltro(estado), Validar.busquedaPedido(texto),
                Rango.desde(rango), PageRequest.of(Math.max(1, page) - 1, tam));
        return new PaginaConConteos<>(PaginaDTO.de(pagina.map(this::resumen)),
                armarConteos(repo.conteoGlobalPorEstado()));
    }

    // ================= ACCIONES =================

    // "Confirmar pedido": guarda el pedido PENDIENTE. Todavía NO mueve el stock.
    @Transactional
    public PedidoDetalle crear(PedidoRequest req, String username) {
        Cliente cliente = clienteDe(username);

        String direccion = Validar.requerido(req.getDireccionEnvio(), "La dirección de envío");
        String distrito = Validar.requerido(req.getDistrito(), "El distrito");
        String telefono = Validar.telefono(req.getTelefonoContacto());
        String metodo = Validar.requerido(req.getMetodoPago(), "El método de pago").toUpperCase();
        if (!METODOS.contains(metodo)) {
            throw new IllegalArgumentException("Método de pago no válido. Usa TARJETA, YAPE o EFECTIVO");
        }

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstadoPedido("PENDIENTE");
        pedido.setMetodoPago(metodo);
        pedido.setDireccionEnvio(direccion);
        pedido.setDistrito(distrito);
        pedido.setTelefonoContacto(telefono);

        BigDecimal subtotal = BigDecimal.ZERO;
        List<CuponService.Linea> lins = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : juntar(req.getItems()).entrySet()) {
            Producto p = productoRepo.findById(e.getKey())
                .orElseThrow(() -> new IllegalArgumentException("Un producto del carrito no existe"));
            if (!visible(p)) {
                throw new IllegalArgumentException("El producto " + p.getNombre() + " ya no está disponible");
            }
            if (p.getStock() < e.getValue()) {
                throw new IllegalArgumentException("Stock insuficiente de " + p.getNombre()
                    + ". Disponible: " + p.getStock());
            }
            // El precio lo pone el servidor, nunca lo que mande el navegador
            BigDecimal sub = p.getPrecioVenta().multiply(BigDecimal.valueOf(e.getValue())).setScale(2, RoundingMode.HALF_UP);

            DetallePedido d = new DetallePedido();
            d.setPedido(pedido);
            d.setProducto(p);
            d.setCantidad(e.getValue());
            d.setPrecioUnitario(p.getPrecioVenta());
            d.setSubtotal(sub);
            pedido.getDetalles().add(d);
            lins.add(new CuponService.Linea(p, sub, e.getValue()));
            subtotal = subtotal.add(sub);
        }

        BigDecimal desc = BigDecimal.ZERO;
        if (req.getCodigoCupon() != null && !req.getCodigoCupon().isBlank()) {
            CuponService.Aplicado a = cuponService.evaluar(req.getCodigoCupon(), lins);
            desc = a.descuento();
            pedido.setIdCupon(a.cupon().getId());
            pedido.setCodigoCupon(a.cupon().getCodigo());
            pedido.setDescuento(desc);
        }
        BigDecimal gravada = subtotal.subtract(desc);
        BigDecimal igv = Calculo.igv(gravada);
        pedido.setSubtotal(gravada);
        pedido.setIgv(igv);
        pedido.setTotal(gravada.add(igv));
        return detalle(repo.save(pedido));
    }

    // Pago simulado: aquí recién se crea la venta, se descuenta el stock y se escribe el kardex.
    // Todo va en una transacción: si algo falla, no queda nada a medias.
    @Transactional
    public PedidoDetalle pagar(Integer id, String username) {
        Pedido pedido = obtener(id, username, false);
        if (!"PENDIENTE".equals(pedido.getEstadoPedido())) {
            throw new IllegalArgumentException("Solo se pueden pagar pedidos pendientes");
        }
        if (pedido.getIdCupon() != null) {
            cuponService.verificarUsos(pedido.getIdCupon());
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
        pedido.setFechaPago(LocalDateTime.now());
        return detalle(repo.save(pedido));
    }

    // Solo se cancela si sigue PENDIENTE (aún no se descontó stock)
    @Transactional
    public PedidoDetalle cancelar(Integer id, String username, boolean esAdmin) {
        Pedido pedido = obtener(id, username, esAdmin);
        if (!"PENDIENTE".equals(pedido.getEstadoPedido())) {
            throw new IllegalArgumentException("Solo se pueden cancelar pedidos pendientes");
        }
        pedido.setEstadoPedido("CANCELADO");
        pedido.setFechaCancelacion(LocalDateTime.now());
        return detalle(repo.save(pedido));
    }

    // ADMIN: marca el pedido pagado como entregado
    @Transactional
    public PedidoDetalle entregar(Integer id) {
        Pedido pedido = repo.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("El pedido no existe"));
        if (!"PAGADO".equals(pedido.getEstadoPedido())) {
            throw new IllegalArgumentException("Solo se entregan pedidos pagados");
        }
        pedido.setEstadoPedido("ENTREGADO");
        pedido.setFechaEntrega(LocalDateTime.now());
        return detalle(repo.save(pedido));
    }

    // ================= AUXILIARES =================

    // Un producto se puede comprar si él y su categoría están activos
    private boolean visible(Producto p) {
        return p.getEstado() && p.getCategoria().getEstado();
    }

    // Valida las líneas y suma las cantidades si un producto viene repetido
    private Map<Integer, Integer> juntar(List<CarritoItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío");
        }
        Map<Integer, Integer> cantidades = new LinkedHashMap<>();
        for (CarritoItem i : items) {
            if (i.getProductoId() == null) {
                throw new IllegalArgumentException("Un producto del carrito no es válido");
            }
            if (i.getCantidad() == null || i.getCantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
            }
            cantidades.merge(i.getProductoId(), i.getCantidad(), Integer::sum);
        }
        return cantidades;
    }

    // Busca el pedido o lanza error si no existe o no es del cliente
    private Pedido obtener(Integer id, String username, boolean esAdmin) {
        Pedido p = repo.findById(id).orElse(null);
        if (p == null || (!esAdmin && !p.getCliente().getId().equals(clienteDe(username).getId()))) {
            throw new IllegalArgumentException("El pedido no existe");
        }
        return p;
    }

    private Cliente clienteDe(String username) {
        return clienteRepo.findByUsuarioUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("Tu usuario no tiene un cliente asociado"));
    }

    private String nombreCliente(Cliente c) {
        return (c.getNombres() + " " + (c.getApellidos() == null ? "" : c.getApellidos())).trim();
    }

    private PedidoResumen resumen(Pedido p) {
        PedidoResumen r = new PedidoResumen();
        r.setId(p.getId());
        r.setCliente(nombreCliente(p.getCliente()));
        r.setFecha(p.getFecha());
        r.setCantidadItems(p.getDetalles().stream().mapToInt(DetallePedido::getCantidad).sum());
        r.setTotal(p.getTotal());
        r.setEstadoPedido(p.getEstadoPedido());
        r.setMetodoPago(p.getMetodoPago());
        r.setImagenUrl(p.getDetalles().isEmpty() ? null : p.getDetalles().get(0).getProducto().getImagenUrl());
        r.setCodigoCupon(p.getCodigoCupon());
        return r;
    }

    private PedidoDetalle detalle(Pedido p) {
        PedidoDetalle d = new PedidoDetalle();
        d.setId(p.getId());
        d.setCliente(nombreCliente(p.getCliente()));
        d.setFecha(p.getFecha());
        d.setEstadoPedido(p.getEstadoPedido());
        d.setMetodoPago(p.getMetodoPago());
        d.setDireccionEnvio(p.getDireccionEnvio());
        d.setDistrito(p.getDistrito());
        d.setTelefonoContacto(p.getTelefonoContacto());
        d.setItems(p.getDetalles().stream().map(x -> new ItemPedidoDTO(
                x.getProducto().getCodigoSku(), x.getProducto().getNombre(), x.getProducto().getImagenUrl(),
                x.getCantidad(), x.getPrecioUnitario(), x.getSubtotal())).toList());
        d.setSubtotal(p.getSubtotal());
        d.setIgv(p.getIgv());
        d.setTotal(p.getTotal());
        d.setFechaPago(p.getFechaPago());
        d.setFechaEntrega(p.getFechaEntrega());
        d.setFechaCancelacion(p.getFechaCancelacion());
        d.setIdVenta(p.getIdVenta());
        d.setCodigoCupon(p.getCodigoCupon());
        d.setDescuento(p.getDescuento());
        if (p.getIdVenta() != null) {
            d.setBoleta(ventaRepo.findById(p.getIdVenta()).map(Venta::getNumeroComprobante).orElse(null));
        }
        return d;
    }
    
    // null o "TODOS" = sin filtro; si no, valida que sea un estado real
    private String estadoFiltro(String estado) {
        if (estado == null || estado.isBlank() || estado.equalsIgnoreCase("TODOS")) {
            return null;
        }
        String e = estado.trim().toUpperCase();
        if (!ESTADOS.contains(e)) {
            throw new IllegalArgumentException("Estado no válido. Usa PENDIENTE, PAGADO, ENTREGADO o CANCELADO");
        }
        return e;
    }

    // Arma {TODOS, PENDIENTE, PAGADO, ENTREGADO, CANCELADO} con ceros donde no hay pedidos
    private Map<String, Long> armarConteos(List<Object[]> filas) {
        Map<String, Long> conteos = new LinkedHashMap<>();
        conteos.put("TODOS", 0L);
        ESTADOS.forEach(s -> conteos.put(s, 0L));
        long todos = 0;
        for (Object[] fila : filas) {
            long n = ((Number) fila[1]).longValue();
            conteos.put((String) fila[0], n);
            todos += n;
        }
        conteos.put("TODOS", todos);
        return conteos;
    }
}