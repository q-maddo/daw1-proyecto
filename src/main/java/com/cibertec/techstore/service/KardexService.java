package com.cibertec.techstore.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.dto.MovimientoKardex;
import com.cibertec.techstore.dto.PaginaDTO;
import com.cibertec.techstore.dto.PaginaKardex;
import com.cibertec.techstore.model.Kardex;
import com.cibertec.techstore.model.Producto;
import com.cibertec.techstore.model.TipoMovimiento;
import com.cibertec.techstore.model.Usuario;
import com.cibertec.techstore.model.VistaKardex;
import com.cibertec.techstore.repository.KardexRepository;
import com.cibertec.techstore.repository.TipoMovimientoRepository;
import com.cibertec.techstore.repository.VistaKardexRepository;
import com.cibertec.techstore.util.Rango;
import com.cibertec.techstore.util.Validar;

@Service
public class KardexService {

    private static final List<String> TIPOS = List.of("ENTRADA", "SALIDA");
    private static final List<String> ORIGENES = List.of("COMPRA", "VENTA", "STOCK INICIAL");

    @Autowired
    private VistaKardexRepository repo;

    @Autowired
    private KardexRepository kardexRepo;

    @Autowired
    private TipoMovimientoRepository tipoRepo;

    // ================= CONSULTAS =================

    // "page" empieza en 1. rango: HOY, 7DIAS, 30DIAS, MES, ANIO o TODO.
    // tipo: TODOS, ENTRADA o SALIDA. origen: TODOS, COMPRA, VENTA o STOCK INICIAL.
    public PaginaKardex listar(String texto, String rango, String tipo, String origen, int page, int size) {
        String t = Validar.busqueda(texto);
        LocalDateTime desde = Rango.desde(rango);
        String tp = filtro(tipo, TIPOS, "Tipo no válido. Usa TODOS, ENTRADA o SALIDA");
        String or = filtro(origen, ORIGENES, "Origen no válido. Usa TODOS, COMPRA, VENTA o STOCK INICIAL");

        int tam = Math.min(Math.max(1, size), 100);
        Page<VistaKardex> pagina = repo.buscar(t, desde, tp, or, PageRequest.of(Math.max(1, page) - 1, tam));

        long entradas = 0;
        long salidas = 0;
        for (Object[] fila : repo.totales(t, desde, tp, or)) {
            long n = ((Number) fila[1]).longValue();
            if ("ENTRADA".equals(fila[0])) {
                entradas = n;
            } else {
                salidas = n;
            }
        }
        return new PaginaKardex(PaginaDTO.de(pagina.map(this::convertir)), entradas, salidas);
    }

    public MovimientoKardex buscarPorId(Integer id) {
        return repo.findById(id).map(this::convertir).orElse(null);
    }

    // CSV de TODO lo que cumple los filtros (no solo de la página que se ve)
    public String exportar(String texto, String rango, String tipo, String origen) {
        List<VistaKardex> lista = repo.buscar(Validar.busqueda(texto), Rango.desde(rango),
                filtro(tipo, TIPOS, "Tipo no válido. Usa TODOS, ENTRADA o SALIDA"),
                filtro(origen, ORIGENES, "Origen no válido. Usa TODOS, COMPRA, VENTA o STOCK INICIAL"),
                PageRequest.of(0, 100000)).getContent();

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        StringBuilder sb = new StringBuilder("\uFEFF");   // BOM para que Excel lea bien las tildes
        sb.append("Fecha,SKU,Producto,Movimiento,Origen,Documento,Cantidad,Stock anterior,Stock actual,Responsable\n");
        for (VistaKardex v : lista) {
            sb.append(v.getFecha().format(formato)).append(',')
              .append(csv(v.getCodigoSku())).append(',')
              .append(csv(v.getProducto())).append(',')
              .append(v.getTipoMovimiento()).append(',')
              .append(csv(v.getOrigen())).append(',')
              .append(csv(v.getDocumentoRef())).append(',')
              .append(v.getCantidad()).append(',')
              .append(v.getStockAnterior()).append(',')
              .append(v.getStockActual()).append(',')
              .append(csv(v.getUsuarioResponsable())).append('\n');
        }
        return sb.toString();
    }

    // ================= REGISTRO (lo llaman Compras, Pedidos y Productos) =================

    // Se ejecuta dentro de la transacción de quien lo llama
    public void registrar(Producto producto, Usuario usuario, String tipoMovimiento,
                          String origen, String documentoRef, Integer cantidad,
                          Integer stockAnterior, Integer stockActual,
                          Integer idCompra, Integer idVenta) {

        TipoMovimiento tipo = tipoRepo.findByNombre(tipoMovimiento)
            .orElseThrow(() -> new IllegalArgumentException("No existe el tipo de movimiento " + tipoMovimiento));

        Kardex k = new Kardex();
        k.setProducto(producto);
        k.setUsuario(usuario);
        k.setTipoMovimiento(tipo);
        k.setFecha(LocalDateTime.now());
        k.setOrigen(origen);
        k.setDocumentoRef(documentoRef);
        k.setCantidad(cantidad);
        k.setStockAnterior(stockAnterior);
        k.setStockActual(stockActual);
        k.setIdCompra(idCompra);
        k.setIdVenta(idVenta);
        kardexRepo.save(k);
    }

    // ================= AUXILIARES =================

    // null o "TODOS" = sin filtro; si no, valida que sea un valor permitido
    private String filtro(String valor, List<String> permitidos, String mensaje) {
        if (valor == null || valor.isBlank() || valor.equalsIgnoreCase("TODOS")) {
            return null;
        }
        String v = valor.trim().toUpperCase();
        if (!permitidos.contains(v)) {
            throw new IllegalArgumentException(mensaje);
        }
        return v;
    }

    private String csv(String v) {
        return "\"" + (v == null ? "" : v.replace("\"", "\"\"")) + "\"";
    }

    private MovimientoKardex convertir(VistaKardex v) {
        boolean compra = "COMPRA".equals(v.getOrigen());
        boolean venta = "VENTA".equals(v.getOrigen());

        MovimientoKardex m = new MovimientoKardex();
        m.setId(v.getId());
        m.setFecha(v.getFecha());
        m.setProductoId(v.getIdProducto());
        m.setCodigoSku(v.getCodigoSku());
        m.setProducto(v.getProducto());
        m.setCategoria(v.getCategoria());
        m.setStockMinimo(v.getStockMinimo());
        m.setTipo(v.getTipoMovimiento());
        m.setOrigen(v.getOrigen());
        m.setDocumento(v.getDocumentoRef());
        m.setCantidad(v.getCantidad());
        m.setStockAnterior(v.getStockAnterior());
        m.setStockActual(v.getStockActual());
        m.setBajoMinimo(v.getStockActual() <= v.getStockMinimo());
        m.setParteEtiqueta(compra ? "Proveedor" : venta ? "Cliente" : null);
        m.setParte(v.getParte());
        m.setPrecioEtiqueta(compra ? "Costo unitario" : venta ? "Precio de venta unitario" : null);
        m.setPrecioUnitario(v.getPrecioUnitario());
        m.setValor(v.getPrecioUnitario() == null ? null
                : v.getPrecioUnitario().multiply(BigDecimal.valueOf(v.getCantidad())));
        m.setResponsable(v.getUsuarioResponsable());
        m.setIdCompra(v.getIdCompra());
        m.setIdVenta(v.getIdVenta());
        return m;
    }
}