package com.cibertec.techstore.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cibertec.techstore.dto.HistorialPrecioDTO;
import com.cibertec.techstore.dto.PaginaDTO;
import com.cibertec.techstore.dto.PaginaProductos;
import com.cibertec.techstore.dto.ProductoAdmin;
import com.cibertec.techstore.dto.ProductoRequest;
import com.cibertec.techstore.model.Categoria;
import com.cibertec.techstore.model.HistorialPrecio;
import com.cibertec.techstore.model.Producto;
import com.cibertec.techstore.model.Proveedor;
import com.cibertec.techstore.model.Usuario;
import com.cibertec.techstore.repository.CategoriaRepository;
import com.cibertec.techstore.repository.HistorialPrecioRepository;
import com.cibertec.techstore.repository.KardexRepository;
import com.cibertec.techstore.repository.ProductoRepository;
import com.cibertec.techstore.repository.ProveedorRepository;
import com.cibertec.techstore.repository.UsuarioRepository;
import com.cibertec.techstore.util.Validar;

@Service
public class ProductoService {

    private static final List<String> ESTADOS = List.of("TODOS", "ACTIVO", "INACTIVO", "BAJO", "AGOTADO");
    private static final List<String> TIPOS = List.of("FISICO", "SOFTWARE");

    @Autowired
    private ProductoRepository repo;

    @Autowired
    private CategoriaRepository categoriaRepo;

    @Autowired
    private ProveedorRepository proveedorRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private KardexService kardexService;

    @Autowired
    private KardexRepository kardexRepo;

    @Autowired
    private HistorialPrecioRepository historialRepo;

    // ================= CONSULTAS =================

    // "page" empieza en 1. estado: TODOS (por defecto, solo activos), ACTIVO, INACTIVO (Desactivados), BAJO o AGOTADO
    public PaginaProductos listar(String texto, Integer categoriaId, Integer proveedorId,
                                  String estado, int page, int size) {
        int tam = Math.min(Math.max(1, size), 100);
        Page<Producto> pagina = repo.buscarAdmin(limpio(texto), categoriaId, proveedorId, estadoValido(estado),
                PageRequest.of(Math.max(1, page) - 1, tam, Sort.by("codigoSku")));
        return new PaginaProductos(PaginaDTO.de(pagina.map(this::convertir)),
                repo.countByEstadoTrue(), repo.contarStockBajo());
    }

    // "Reponer ahora" del dashboard y de las notificaciones
    public List<ProductoAdmin> stockBajo() {
        return repo.stockBajoCritico().stream().map(this::convertir).toList();
    }

    public ProductoAdmin buscarPorId(Integer id) {
        return repo.findById(id).map(this::convertir).orElse(null);
    }

    // "Historial de cambios de precio" del formulario. Devuelve null si el producto no existe.
    public List<HistorialPrecioDTO> historialPrecios(Integer id) {
        if (!repo.existsById(id)) {
            return null;
        }
        return historialRepo.findByProductoIdOrderByFechaDescIdDesc(id).stream()
                .map(h -> new HistorialPrecioDTO(h.getFecha(), h.getCampo(), h.getValorAnterior(),
                        h.getValorNuevo(), h.getUsuario().getNombreCompleto()))
                .toList();
    }

    // ================= ALTA Y EDICIÓN =================

    // Si el toggle de stock inicial está activo, el producto nace con ese stock
    // y se registra una ENTRADA "STOCK INICIAL" en el Kardex.
    @Transactional
    public ProductoAdmin agregar(ProductoRequest r, String username) {
        String sku = Validar.requerido(r.getCodigoSku(), "El SKU").toUpperCase();
        if (repo.existsByCodigoSku(sku)) {
            throw new IllegalArgumentException("Ya existe un producto con el SKU " + sku);
        }
        int inicial = stockInicial(r);

        Producto p = new Producto();
        p.setCodigoSku(sku);
        aplicar(p, r);
        p.setStock(inicial);
        p = repo.save(p);

        if (inicial > 0) {
            Usuario u = usuarioRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no válido"));
            kardexService.registrar(p, u, "ENTRADA", "STOCK INICIAL", null, inicial, 0, inicial, null, null);
        }
        return convertir(p);
    }

    // El SKU y el stock no se cambian desde aquí.
    // Si cambia el precio de compra o el de venta, cada cambio deja una fila en historial_precio.
    @Transactional
    public ProductoAdmin actualizar(Integer id, ProductoRequest r, String username) {
        Producto p = repo.findById(id).orElse(null);
        if (p == null) {
            return null;
        }
        if (r.getCodigoSku() != null && !r.getCodigoSku().trim().equalsIgnoreCase(p.getCodigoSku())) {
            throw new IllegalArgumentException("El SKU no se puede cambiar");
        }
        if (Boolean.TRUE.equals(r.getRegistrarStockInicial())
                || (r.getStockInicial() != null && r.getStockInicial() != 0)) {
            throw new IllegalArgumentException("El stock solo cambia con compras y ventas");
        }
        BigDecimal compraAntes = p.getPrecioCompra();
        BigDecimal ventaAntes = p.getPrecioVenta();

        aplicar(p, r);
        p = repo.save(p);

        registrarCambioPrecio(p, "PRECIO_VENTA", ventaAntes, p.getPrecioVenta(), username);
        registrarCambioPrecio(p, "PRECIO_COMPRA", compraAntes, p.getPrecioCompra(), username);
        return convertir(p);
    }

    // Activar o desactivar (soft delete y reactivación)
    public ProductoAdmin cambiarEstado(Integer id, boolean activo) {
        Producto p = repo.findById(id).orElse(null);
        if (p == null) {
            return null;
        }
        p.setEstado(activo);
        return convertir(repo.save(p));
    }

    // Desactivación masiva (selección múltiple). Devuelve cuántos se desactivaron.
    @Transactional
    public int desactivar(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos un producto");
        }
        List<Producto> lista = repo.findAllById(ids);
        lista.forEach(p -> p.setEstado(false));
        repo.saveAll(lista);
        return lista.size();
    }

    // ================= EXPORTAR =================

    // CSV de los ids elegidos, o de todo lo que cumpla los filtros si no se eligió ninguno
    public String exportar(List<Integer> ids, String texto, Integer categoriaId, Integer proveedorId, String estado) {
        List<Producto> lista = (ids != null && !ids.isEmpty())
                ? repo.findAllById(ids)
                : repo.buscarAdmin(limpio(texto), categoriaId, proveedorId, estadoValido(estado),
                        PageRequest.of(0, 100000, Sort.by("codigoSku"))).getContent();

        StringBuilder sb = new StringBuilder("\uFEFF");   // BOM para que Excel lea bien las tildes
        sb.append("SKU,Producto,Marca,Categoría,Proveedor,Costo,Precio,Stock,Mínimo,Activo\n");
        for (Producto p : lista) {
            sb.append(csv(p.getCodigoSku())).append(',')
              .append(csv(p.getNombre())).append(',')
              .append(csv(p.getMarca())).append(',')
              .append(csv(p.getCategoria().getNombre())).append(',')
              .append(csv(p.getProveedor().getRazonSocial())).append(',')
              .append(p.getPrecioCompra()).append(',')
              .append(p.getPrecioVenta()).append(',')
              .append(p.getStock()).append(',')
              .append(p.getStockMinimo()).append(',')
              .append(p.getEstado() ? "Sí" : "No").append('\n');
        }
        return sb.toString();
    }

    // ================= AUXILIARES =================

    // Valida el formulario y lo copia al producto (sin tocar SKU ni stock)
    private void aplicar(Producto p, ProductoRequest r) {
        String tipo = Validar.requerido(r.getTipo(), "El tipo").toUpperCase();
        if (!TIPOS.contains(tipo)) {
            throw new IllegalArgumentException("El tipo debe ser FISICO o SOFTWARE");
        }
        if (r.getCategoriaId() == null || r.getProveedorId() == null) {
            throw new IllegalArgumentException("Elige la categoría y el proveedor");
        }
        Categoria c = categoriaRepo.findById(r.getCategoriaId())
            .filter(Categoria::getEstado)
            .orElseThrow(() -> new IllegalArgumentException("La categoría no existe o está inactiva"));
        Proveedor pv = proveedorRepo.findById(r.getProveedorId())
            .filter(Proveedor::getEstado)
            .orElseThrow(() -> new IllegalArgumentException("El proveedor no existe o está inactivo"));

        BigDecimal compra = r.getPrecioCompra();
        BigDecimal venta = r.getPrecioVenta();
        if (compra == null || compra.signum() <= 0) {
            throw new IllegalArgumentException("El precio de compra debe ser mayor a 0");
        }
        if (venta == null || venta.signum() <= 0) {
            throw new IllegalArgumentException("El precio de venta debe ser mayor a 0");
        }
        if (venta.compareTo(compra) < 0) {
            throw new IllegalArgumentException("El precio de venta no puede ser menor al de compra");
        }
        if (r.getStockMinimo() == null || r.getStockMinimo() < 0) {
            throw new IllegalArgumentException("El stock mínimo no puede ser negativo");
        }
        String descripcion = r.getDescripcion() == null ? null : r.getDescripcion().trim();
        if (descripcion != null && descripcion.length() > 500) {
            throw new IllegalArgumentException("La descripción admite hasta 500 caracteres");
        }
        String imagen = r.getImagenUrl() == null || r.getImagenUrl().isBlank() ? null : r.getImagenUrl().trim();
        if (imagen != null && imagen.length() > 300) {
            throw new IllegalArgumentException("La URL de la imagen admite hasta 300 caracteres");
        }

        String marca = Validar.requerido(r.getMarca(), "La marca");
        if (marca.length() > 50) {
            throw new IllegalArgumentException("La marca admite hasta 50 caracteres");
        }

        p.setNombre(Validar.requerido(r.getNombre(), "El nombre"));
        p.setMarca(marca);
        p.setTipo(tipo);
        p.setDescripcion(descripcion == null || descripcion.isEmpty() ? null : descripcion);
        p.setImagenUrl(imagen);
        p.setCategoria(c);
        p.setProveedor(pv);
        p.setPrecioCompra(compra);
        p.setPrecioVenta(venta);
        p.setStockMinimo(r.getStockMinimo());
    }

    // Guarda una fila en historial_precio solo si el valor realmente cambió
    private void registrarCambioPrecio(Producto p, String campo, BigDecimal anterior, BigDecimal nuevo, String username) {
        if (anterior.compareTo(nuevo) == 0) {
            return;
        }
        Usuario u = usuarioRepo.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("Usuario no válido"));
        HistorialPrecio h = new HistorialPrecio();
        h.setProducto(p);
        h.setUsuario(u);
        h.setFecha(LocalDateTime.now());
        h.setCampo(campo);
        h.setValorAnterior(anterior);
        h.setValorNuevo(nuevo);
        historialRepo.save(h);
    }

    // Regla del toggle: no se puede mandar stock inicial si no se activó la opción
    private int stockInicial(ProductoRequest r) {
        boolean activo = Boolean.TRUE.equals(r.getRegistrarStockInicial());
        Integer valor = r.getStockInicial();
        if (!activo) {
            if (valor != null && valor != 0) {
                throw new IllegalArgumentException("Para registrar un stock inicial activa la opción \"Stock inicial\"");
            }
            return 0;
        }
        if (valor == null || valor <= 0) {
            throw new IllegalArgumentException("El stock inicial debe ser mayor a 0");
        }
        return valor;
    }

    private String estadoValido(String estado) {
        String e = (estado == null || estado.isBlank()) ? "TODOS" : estado.trim().toUpperCase();
        if (!ESTADOS.contains(e)) {
            throw new IllegalArgumentException("Estado no válido. Usa TODOS, ACTIVO, INACTIVO, BAJO o AGOTADO");
        }
        return e;
    }

    private String limpio(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }

    private String csv(String v) {
        return "\"" + (v == null ? "" : v.replace("\"", "\"\"")) + "\"";
    }

    private ProductoAdmin convertir(Producto p) {
        int stock = p.getStock();
        int min = p.getStockMinimo();

        ProductoAdmin d = new ProductoAdmin();
        d.setId(p.getId());
        d.setCodigoSku(p.getCodigoSku());
        d.setNombre(p.getNombre());
        d.setMarca(p.getMarca());
        d.setTipo(p.getTipo());
        d.setDescripcion(p.getDescripcion());
        d.setImagenUrl(p.getImagenUrl());
        d.setCategoriaId(p.getCategoria().getId());
        d.setCategoria(p.getCategoria().getNombre());
        d.setProveedorId(p.getProveedor().getId());
        d.setProveedor(p.getProveedor().getRazonSocial());
        d.setPrecioCompra(p.getPrecioCompra());
        d.setPrecioVenta(p.getPrecioVenta());
        d.setMargen(p.getPrecioVenta().signum() > 0
                ? p.getPrecioVenta().subtract(p.getPrecioCompra()).multiply(BigDecimal.valueOf(100))
                        .divide(p.getPrecioVenta(), 0, RoundingMode.HALF_UP).intValue()
                : null);
        d.setStock(stock);
        d.setStockMinimo(min);
        d.setEstadoStock(stock == 0 ? "AGOTADO" : stock <= min ? "BAJO" : "OK");
        d.setNivelStock(min <= 0 ? (stock > 0 ? 100 : 0)
                : Math.min(100, (int) Math.round(stock * 100.0 / (min * 3))));
        d.setCantidadSugerida(Math.max(1, min * 3 - stock));
        d.setActivo(p.getEstado());
        d.setEvolucionStock(kardexRepo.evolucionStock(p.getId()));
        return d;
    }
}