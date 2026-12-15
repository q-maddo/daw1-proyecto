package com.cibertec.techstore.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cibertec.techstore.dto.BorradorDTO;
import com.cibertec.techstore.dto.CompraCalculo;
import com.cibertec.techstore.dto.CompraDetalle;
import com.cibertec.techstore.dto.CompraItem;
import com.cibertec.techstore.dto.CompraRegistrada;
import com.cibertec.techstore.dto.CompraRequest;
import com.cibertec.techstore.dto.CompraResumen;
import com.cibertec.techstore.dto.ItemBorrador;
import com.cibertec.techstore.dto.ItemPedidoDTO;
import com.cibertec.techstore.dto.LineaCompra;
import com.cibertec.techstore.dto.MovimientoCompra;
import com.cibertec.techstore.dto.PaginaDTO;
import com.cibertec.techstore.model.Compra;
import com.cibertec.techstore.model.CompraBorrador;
import com.cibertec.techstore.model.DetalleCompra;
import com.cibertec.techstore.model.DetalleCompraBorrador;
import com.cibertec.techstore.model.Producto;
import com.cibertec.techstore.model.Proveedor;
import com.cibertec.techstore.model.Usuario;
import com.cibertec.techstore.repository.CompraBorradorRepository;
import com.cibertec.techstore.repository.CompraRepository;
import com.cibertec.techstore.repository.ProductoRepository;
import com.cibertec.techstore.repository.ProveedorRepository;
import com.cibertec.techstore.repository.UsuarioRepository;
import com.cibertec.techstore.util.Calculo;
import com.cibertec.techstore.util.Validar;

@Service
public class CompraService {

    // Línea ya validada: el producto real, la cantidad y el costo que se va a usar
    private record Linea(Producto producto, int cantidad, BigDecimal precio) {
        BigDecimal importe() {
            return precio.multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
        }
    }

    @Autowired
    private CompraRepository repo;

    @Autowired
    private CompraBorradorRepository borradorRepo;

    @Autowired
    private ProductoRepository productoRepo;

    @Autowired
    private ProveedorRepository proveedorRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private KardexService kardexService;
    
    @Autowired
    private AvisoStockService avisoService;

    // ================= CONSULTAS =================

    // Historial. "page" empieza en 1. texto busca por N° de factura o proveedor.
    public PaginaDTO<CompraResumen> listar(String texto, int page, int size) {
        int tam = Math.min(Math.max(1, size), 100);
        Page<CompraResumen> pagina = repo.buscar(Validar.busqueda(texto), PageRequest.of(Math.max(1, page) - 1, tam));
        return PaginaDTO.de(pagina);
    }

    public CompraDetalle buscarPorId(Integer id) {
        return repo.findById(id).map(this::detalle).orElse(null);
    }

    // El Kardex enlaza por el número de documento (ej. F001-000087)
    public CompraDetalle buscarPorNumero(String numero) {
        return repo.findByNumeroComprobante(numero).map(this::detalle).orElse(null);
    }

    // Se muestra antes de guardar; es el mismo que se asigna al registrar
    public String siguienteNumero() {
        return "F001-" + String.format("%06d", repo.count() + 1);
    }

    // ================= CALCULAR =================

    // Vista previa mientras se arma la compra. No guarda nada y es permisiva:
    // ignora líneas sin producto y toma los datos que faltan como 0.
    public CompraCalculo calcular(CompraRequest r) {
        List<LineaCompra> lineas = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        if (r.getItems() != null) {
            for (CompraItem i : r.getItems()) {
                Producto p = i.getProductoId() == null ? null : productoRepo.findById(i.getProductoId()).orElse(null);
                if (p == null) {
                    continue;
                }
                int cantidad = i.getCantidad() == null ? 0 : Math.max(0, i.getCantidad());
                BigDecimal precio = i.getPrecioUnitario() == null ? BigDecimal.ZERO : i.getPrecioUnitario().max(BigDecimal.ZERO);
                BigDecimal importe = precio.multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
                int nuevo = p.getStock() + cantidad;

                lineas.add(new LineaCompra(p.getId(), p.getCodigoSku(), p.getNombre(), p.getStock(), nuevo,
                        p.getStockMinimo(), nuevo > p.getStockMinimo(), cantidad, precio, importe));
                subtotal = subtotal.add(importe);
            }
        }
        BigDecimal igv = Calculo.igv(subtotal);
        return new CompraCalculo(lineas, subtotal, igv, subtotal.add(igv));
    }

    // ================= REGISTRAR =================

    // Si algo falla (RuntimeException) se hace ROLLBACK de todo: compra, stock y Kardex.
    @Transactional
    public CompraRegistrada registrar(CompraRequest r, String username) {
        Usuario usuario = usuarioRepo.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("Usuario no válido"));
        Proveedor proveedor = proveedorActivo(r.getProveedorId());
        List<Linea> lineas = validarLineas(r, proveedor);

        Compra compra = new Compra();
        compra.setProveedor(proveedor);
        compra.setUsuario(usuario);
        compra.setTipoComprobante("FACTURA");
        compra.setNumeroComprobante(siguienteNumero());
        compra.setFecha(LocalDate.now());

        BigDecimal subtotal = BigDecimal.ZERO;
        List<Integer> stocksAnteriores = new ArrayList<>();
        for (Linea l : lineas) {
            DetalleCompra d = new DetalleCompra();
            d.setCompra(compra);
            d.setProducto(l.producto());
            d.setCantidad(l.cantidad());
            d.setPrecioUnitario(l.precio());
            d.setSubtotal(l.importe());
            compra.getDetalles().add(d);
            subtotal = subtotal.add(l.importe());
        }
        BigDecimal igv = Calculo.igv(subtotal);
        compra.setSubtotal(subtotal);
        compra.setIgv(igv);
        compra.setTotal(subtotal.add(igv));
        compra = repo.save(compra);

        // Sube el stock y el Kardex anota una ENTRADA por cada producto
        List<MovimientoCompra> movimientos = new ArrayList<>();
        for (Linea l : lineas) {
            Producto p = l.producto();
            int anterior = p.getStock();
            p.setStock(anterior + l.cantidad());
            productoRepo.save(p);
            kardexService.registrar(p, usuario, "ENTRADA", "COMPRA", compra.getNumeroComprobante(),
                    l.cantidad(), anterior, anterior + l.cantidad(), compra.getId(), null);
            avisoService.notificar(p);
            movimientos.add(new MovimientoCompra(p.getNombre(), l.cantidad(), anterior, anterior + l.cantidad()));
        }

        // Si venía de un borrador, ya no hace falta
        if (r.getBorradorId() != null) {
            borradorRepo.findById(r.getBorradorId()).ifPresent(borradorRepo::delete);
        }
        return new CompraRegistrada(detalle(compra), movimientos);
    }

    // ================= BORRADORES =================

    public List<BorradorDTO> listarBorradores() {
        return borradorRepo.findAllByOrderByActualizadoDesc().stream().map(this::borrador).toList();
    }

    // "Retomar": trae el proveedor y los productos para volver a cargar la pantalla
    public BorradorDTO buscarBorrador(Integer id) {
        return borradorRepo.findById(id).map(this::borrador).orElse(null);
    }

    @Transactional
    public BorradorDTO guardarBorrador(CompraRequest r, String username) {
        Usuario usuario = usuarioRepo.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("Usuario no válido"));
        Proveedor proveedor = proveedorActivo(r.getProveedorId());
        List<Linea> lineas = validarLineas(r, proveedor);

        CompraBorrador b = new CompraBorrador();
        b.setProveedor(proveedor);
        b.setUsuario(usuario);
        b.setCreado(LocalDateTime.now());
        b.setActualizado(LocalDateTime.now());
        agregarLineas(b, lineas);
        return borrador(borradorRepo.save(b));
    }

    // Devuelve null si el borrador no existe
    @Transactional
    public BorradorDTO actualizarBorrador(Integer id, CompraRequest r) {
        CompraBorrador b = borradorRepo.findById(id).orElse(null);
        if (b == null) {
            return null;
        }
        Proveedor proveedor = proveedorActivo(r.getProveedorId());
        List<Linea> lineas = validarLineas(r, proveedor);

        // Se vacía y se guarda antes de volver a llenar, para no chocar con la restricción de producto único
        b.getDetalles().clear();
        borradorRepo.saveAndFlush(b);

        b.setProveedor(proveedor);
        b.setActualizado(LocalDateTime.now());
        agregarLineas(b, lineas);
        return borrador(borradorRepo.save(b));
    }

    // Los borradores no son un registro contable: se eliminan de verdad
    public boolean eliminarBorrador(Integer id) {
        if (!borradorRepo.existsById(id)) {
            return false;
        }
        borradorRepo.deleteById(id);
        return true;
    }

    // ================= AUXILIARES =================

    private Proveedor proveedorActivo(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("Elige un proveedor");
        }
        return proveedorRepo.findById(id)
            .filter(Proveedor::getEstado)
            .orElseThrow(() -> new IllegalArgumentException("El proveedor no existe o está inactivo"));
    }

    // Reglas de una compra: al menos un producto, sin repetidos, cantidades y costos mayores a 0,
    // y cada producto debe estar activo y ser de ese proveedor.
    private List<Linea> validarLineas(CompraRequest r, Proveedor proveedor) {
        if (r.getItems() == null || r.getItems().isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un producto");
        }
        Set<Integer> vistos = new HashSet<>();
        List<Linea> lineas = new ArrayList<>();
        for (CompraItem i : r.getItems()) {
            if (i.getProductoId() == null) {
                throw new IllegalArgumentException("Elige un producto en cada línea");
            }
            if (!vistos.add(i.getProductoId())) {
                throw new IllegalArgumentException("Un producto está repetido en la compra");
            }
            if (i.getCantidad() == null || i.getCantidad() <= 0) {
                throw new IllegalArgumentException("Todas las cantidades deben ser mayores a 0");
            }
            Producto p = productoRepo.findById(i.getProductoId())
                .orElseThrow(() -> new IllegalArgumentException("Un producto de la compra no existe"));
            if (!p.getEstado()) {
                throw new IllegalArgumentException("El producto " + p.getNombre() + " está inactivo");
            }
            if (!p.getProveedor().getId().equals(proveedor.getId())) {
                throw new IllegalArgumentException(p.getNombre() + " no es de " + proveedor.getRazonSocial());
            }
            BigDecimal precio = i.getPrecioUnitario() != null ? i.getPrecioUnitario() : p.getPrecioCompra();
            if (precio.signum() <= 0) {
                throw new IllegalArgumentException("Todos los costos unitarios deben ser mayores a 0");
            }
            lineas.add(new Linea(p, i.getCantidad(), precio));
        }
        return lineas;
    }

    private void agregarLineas(CompraBorrador b, List<Linea> lineas) {
        for (Linea l : lineas) {
            DetalleCompraBorrador d = new DetalleCompraBorrador();
            d.setBorrador(b);
            d.setProducto(l.producto());
            d.setCantidad(l.cantidad());
            d.setPrecioUnitario(l.precio());
            b.getDetalles().add(d);
        }
    }

    private CompraDetalle detalle(Compra c) {
        CompraDetalle d = new CompraDetalle();
        d.setId(c.getId());
        d.setNumeroComprobante(c.getNumeroComprobante());
        d.setTipoComprobante(c.getTipoComprobante());
        d.setProveedorId(c.getProveedor().getId());
        d.setProveedor(c.getProveedor().getRazonSocial());
        d.setRuc(c.getProveedor().getRuc());
        d.setFecha(c.getFecha());
        d.setRegistradoPor(c.getUsuario().getNombreCompleto());
        d.setItems(c.getDetalles().stream().map(x -> new ItemPedidoDTO(
                x.getProducto().getCodigoSku(), x.getProducto().getNombre(), x.getProducto().getImagenUrl(),
                x.getCantidad(), x.getPrecioUnitario(), x.getSubtotal())).toList());
        d.setSubtotal(c.getSubtotal());
        d.setIgv(c.getIgv());
        d.setTotal(c.getTotal());
        return d;
    }

    private BorradorDTO borrador(CompraBorrador b) {
        List<ItemBorrador> items = b.getDetalles().stream().map(x -> new ItemBorrador(
                x.getProducto().getId(), x.getProducto().getCodigoSku(), x.getProducto().getNombre(),
                x.getCantidad(), x.getPrecioUnitario())).toList();
        BigDecimal subtotal = items.stream()
                .map(i -> i.getPrecioUnitario().multiply(BigDecimal.valueOf(i.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        BigDecimal igv = Calculo.igv(subtotal);
        return new BorradorDTO(b.getId(), "BOR-" + String.format("%04d", b.getId()),
                b.getProveedor().getId(), b.getProveedor().getRazonSocial(), items.size(), items,
                subtotal, igv, subtotal.add(igv), b.getCreado(), b.getActualizado());
    }
}