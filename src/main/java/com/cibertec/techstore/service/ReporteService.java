package com.cibertec.techstore.service;

import static java.math.BigDecimal.ZERO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cibertec.techstore.dto.PaginaDTO;
import com.cibertec.techstore.dto.ReporteDTO.*;
import com.cibertec.techstore.model.Cupon;
import com.cibertec.techstore.model.DetalleVenta;
import com.cibertec.techstore.model.Producto;
import com.cibertec.techstore.model.Venta;
import com.cibertec.techstore.repository.CuponRepository;
import com.cibertec.techstore.repository.PedidoRepository;
import com.cibertec.techstore.repository.VentaRepository;
import com.cibertec.techstore.util.Calculo;
import com.cibertec.techstore.util.Rango;
import com.cibertec.techstore.util.Validar;

// Todo sale de las boletas (ventas) y del costo de compra de cada producto.
@Service
@Transactional(readOnly = true)
public class ReporteService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);
    private static final BigDecimal UMBRAL_ALERTA = BigDecimal.valueOf(15);   // margen menor a 15% = alerta
    private static final List<String> METODOS = List.of("TARJETA", "YAPE", "EFECTIVO");
    private static final List<String> DIAS = List.of("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom");
    private static final List<String> FILTROS = List.of("TODAS", "CON_CUPON", "SIN_CUPON", "ALERTA_MARGEN");

    // Línea de una boleta con la parte del descuento que le toca
    private record Linea(Producto producto, int cantidad, BigDecimal bruto, BigDecimal descuento, BigDecimal costo) {
        BigDecimal neto() {
            return bruto.subtract(descuento);
        }
    }

    // Boleta ya calculada. neto = op. gravada (después del descuento), sin IGV.
    private record Boleta(Venta venta, Integer pedidoId, String metodo, List<Linea> lineas,
                          BigDecimal bruto, BigDecimal descuento, BigDecimal neto, BigDecimal costo) {
        BigDecimal ganancia() {
            return neto.subtract(costo);
        }
    }

    private static class Acum {
        long unidades;
        BigDecimal neto = ZERO;
        BigDecimal costo = ZERO;
    }

    @Autowired
    private VentaRepository ventaRepo;

    @Autowired
    private PedidoRepository pedidoRepo;

    @Autowired
    private CuponRepository cuponRepo;

    // ================= RESUMEN =================

    public Resumen resumen(String rango, LocalDate d, LocalDate h) {
        List<Boleta> b = cargar(rango, d, h);
        BigDecimal bruto = sum(b, Boleta::bruto);
        BigDecimal desc = sum(b, Boleta::descuento);
        BigDecimal neto = sum(b, Boleta::neto);
        BigDecimal costo = sum(b, Boleta::costo);
        BigDecimal ganancia = neto.subtract(costo);
        BigDecimal ganancia0 = bruto.subtract(costo);
        BigDecimal igv0 = Calculo.igv(bruto);
        return new Resumen(b.size(), bruto, desc, neto, sum(b, x -> x.venta().getIgv()),
                sum(b, x -> x.venta().getTotal()), costo, ganancia, pct(ganancia, neto),
                igv0, bruto.add(igv0), ganancia0, pct(ganancia0, bruto));
    }

    // ================= CAJA =================

    public Caja caja(String rango, LocalDate d, LocalDate h) {
        List<Boleta> b = cargar(rango, d, h);
        BigDecimal total = sum(b, x -> x.venta().getTotal());
        Map<String, List<Boleta>> por = new LinkedHashMap<>();
        METODOS.forEach(m -> por.put(m, new ArrayList<>()));
        b.forEach(x -> por.computeIfAbsent(x.metodo(), k -> new ArrayList<>()).add(x));
        List<CajaFila> filas = por.entrySet().stream().map(e -> filaCaja(e.getKey(), e.getValue(), total)).toList();
        return new Caja(filas, filaCaja("TOTAL", b, total));
    }

    private CajaFila filaCaja(String metodo, List<Boleta> l, BigDecimal totalGeneral) {
        BigDecimal t = sum(l, x -> x.venta().getTotal());
        return new CajaFila(metodo, l.size(), sum(l, Boleta::bruto), sum(l, Boleta::descuento), t, pct(t, totalGeneral));
    }

    // ================= MARGEN =================

    public Margen margen(String rango, LocalDate d, LocalDate h) {
        Map<Integer, Producto> productos = new LinkedHashMap<>();
        Map<Integer, Acum> porProducto = new HashMap<>();
        Map<String, Acum> porCategoria = new LinkedHashMap<>();

        for (Boleta b : cargar(rango, d, h)) {
            for (Linea l : b.lineas()) {
                Producto p = l.producto();
                productos.putIfAbsent(p.getId(), p);
                acumular(porProducto.computeIfAbsent(p.getId(), k -> new Acum()), l);
                acumular(porCategoria.computeIfAbsent(p.getCategoria().getNombre(), k -> new Acum()), l);
            }
        }
        List<MargenProducto> lista = productos.values().stream().map(p -> {
            Acum a = porProducto.get(p.getId());
            BigDecimal gan = a.neto.subtract(a.costo);
            return new MargenProducto(p.getId(), p.getCodigoSku(), p.getNombre(), p.getCategoria().getNombre(),
                    a.unidades, a.neto, a.costo, gan, pct(gan, a.neto));
        }).sorted(Comparator.comparing(MargenProducto::ganancia).reversed()).toList();

        List<MargenCategoria> cats = porCategoria.entrySet().stream().map(e -> {
            Acum a = e.getValue();
            BigDecimal gan = a.neto.subtract(a.costo);
            return new MargenCategoria(e.getKey(), a.neto, a.costo, gan, pct(gan, a.neto));
        }).toList();
        return new Margen(cats, lista);
    }

    private void acumular(Acum a, Linea l) {
        a.unidades += l.cantidad();
        a.neto = a.neto.add(l.neto());
        a.costo = a.costo.add(l.costo());
    }

    // ================= DESCUENTOS POR CUPÓN =================

    public Descuentos descuentos(String rango, LocalDate d, LocalDate h) {
        List<Boleta> b = cargar(rango, d, h);
        List<Boleta> con = b.stream().filter(x -> x.venta().getIdCupon() != null).toList();
        List<Boleta> sin = b.stream().filter(x -> x.venta().getIdCupon() == null).toList();

        List<DescuentoCupon> cupones = new ArrayList<>();
        for (Cupon c : cuponRepo.findAll()) {
            List<Boleta> l = con.stream().filter(x -> x.venta().getIdCupon().equals(c.getId())).toList();
            BigDecimal bruto = sum(l, Boleta::bruto);
            BigDecimal neto = sum(l, Boleta::neto);
            BigDecimal gan = sum(l, Boleta::ganancia);
            BigDecimal gan0 = bruto.subtract(sum(l, Boleta::costo));
            cupones.add(new DescuentoCupon(c.getCodigo(), l.size(), bruto, sum(l, Boleta::descuento), neto, gan,
                    pct(gan, neto), pct(gan0, bruto)));
        }
        return new Descuentos(con.size(), b.size(), ticket(con), ticket(sin), sum(b, Boleta::descuento),
                sum(con, Boleta::ganancia), cupones);
    }

    private BigDecimal ticket(List<Boleta> l) {
        return l.isEmpty() ? ZERO : sum(l, Boleta::neto).divide(BigDecimal.valueOf(l.size()), 2, RoundingMode.HALF_UP);
    }

    // ================= AUDITORÍA DE BOLETAS =================

    // filtro: TODAS, CON_CUPON, SIN_CUPON o ALERTA_MARGEN. texto busca boleta, PED-n, cliente o cupón. "page" empieza en 1.
    public Auditoria auditoria(String rango, LocalDate d, LocalDate h, String texto, String filtro, int page, int size) {
        String f = (filtro == null || filtro.isBlank()) ? "TODAS" : filtro.trim().toUpperCase();
        if (!FILTROS.contains(f)) {
            throw new IllegalArgumentException("Filtro no válido. Usa TODAS, CON_CUPON, SIN_CUPON o ALERTA_MARGEN");
        }
        String t = Validar.busquedaPedido(texto);
        String tl = t == null ? null : t.toLowerCase();

        List<Boleta> b = cargar(rango, d, h);
        List<AuditoriaFila> todas = b.stream().map(this::filaAuditoria).toList();
        List<AuditoriaFila> filtradas = todas.stream()
            .filter(r -> switch (f) {
                case "CON_CUPON" -> r.cupon() != null;
                case "SIN_CUPON" -> r.cupon() == null;
                case "ALERTA_MARGEN" -> r.alertaMargen();
                default -> true;
            })
            .filter(r -> tl == null || (r.boleta() + " " + (r.pedidoId() == null ? "" : r.pedidoId()) + " "
                    + r.cliente() + " " + (r.cupon() == null ? "" : r.cupon())).toLowerCase().contains(tl))
            .toList();

        int tam = Math.min(Math.max(1, size), 100);
        int pagina = Math.max(1, page);
        int desde = Math.min((pagina - 1) * tam, filtradas.size());
        int hasta = Math.min(desde + tam, filtradas.size());
        return new Auditoria(new PaginaDTO<>(filtradas.subList(desde, hasta), pagina, tam, filtradas.size()),
                todas.size(), todas.stream().filter(r -> r.cupon() != null).count(),
                todas.stream().filter(AuditoriaFila::alertaMargen).count(), sum(b, Boleta::descuento));
    }

    private AuditoriaFila filaAuditoria(Boleta x) {
        Venta v = x.venta();
        BigDecimal margen = pct(x.ganancia(), x.neto());
        boolean alerta = x.neto().signum() > 0 && margen.compareTo(UMBRAL_ALERTA) < 0;
        String cliente = (v.getCliente().getNombres() + " "
                + (v.getCliente().getApellidos() == null ? "" : v.getCliente().getApellidos())).trim();
        return new AuditoriaFila(v.getId(), v.getFecha(), v.getNumeroComprobante(), x.pedidoId(), cliente,
                v.getCodigoCupon(), x.bruto(), x.descuento(), x.neto(), margen, alerta);
    }

    // ================= MAPA DE CALOR =================

    public MapaCalor mapaCalor(String rango, LocalDate d, LocalDate h) {
        List<Boleta> b = cargar(rango, d, h);
        BigDecimal[][] m = new BigDecimal[7][24];
        for (BigDecimal[] fila : m) {
            Arrays.fill(fila, ZERO);
        }
        for (Boleta x : b) {
            LocalDateTime f = x.venta().getFecha();
            int dia = f.getDayOfWeek().getValue() - 1;
            m[dia][f.getHour()] = m[dia][f.getHour()].add(x.venta().getTotal());
        }
        int bd = 0, bh = 0;
        BigDecimal mejor = ZERO;
        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 24; j++) {
                if (m[i][j].compareTo(mejor) > 0) {
                    mejor = m[i][j];
                    bd = i;
                    bh = j;
                }
            }
        }
        List<List<BigDecimal>> montos = Arrays.stream(m).map(Arrays::asList).toList();
        return new MapaCalor(DIAS, montos, sum(b, x -> x.venta().getTotal()), b.size(),
                mejor.signum() > 0 ? DIAS.get(bd) : null, mejor.signum() > 0 ? bh : null, mejor);
    }

    // ================= AUXILIARES =================

    // Boletas del período con el descuento repartido entre las líneas que el cupón cubre
    private List<Boleta> cargar(String rango, LocalDate d, LocalDate h) {
        LocalDateTime desde = Rango.desde(rango, d);
        LocalDateTime hasta = Rango.hasta(d, h);

        Map<Integer, Cupon> cupones = new HashMap<>();
        cuponRepo.findAll().forEach(c -> cupones.put(c.getId(), c));
        Map<Integer, Object[]> pedidos = new HashMap<>();
        for (Object[] f : pedidoRepo.pedidoPorVenta()) {
            pedidos.put((Integer) f[0], f);
        }

        List<Boleta> lista = new ArrayList<>();
        for (Venta v : ventaRepo.findByFechaGreaterThanEqualAndFechaLessThanOrderByFechaDesc(desde, hasta)) {
            Cupon c = v.getIdCupon() == null ? null : cupones.get(v.getIdCupon());
            BigDecimal elegible = ZERO;
            for (DetalleVenta dv : v.getDetalles()) {
                if (aplica(c, dv.getProducto())) {
                    elegible = elegible.add(dv.getSubtotal());
                }
            }
            List<Linea> lineas = new ArrayList<>();
            BigDecimal bruto = ZERO;
            BigDecimal costo = ZERO;
            for (DetalleVenta dv : v.getDetalles()) {
                Producto p = dv.getProducto();
                BigDecimal desc = elegible.signum() > 0 && aplica(c, p)
                        ? v.getDescuento().multiply(dv.getSubtotal()).divide(elegible, 2, RoundingMode.HALF_UP) : ZERO;
                BigDecimal cost = p.getPrecioCompra().multiply(BigDecimal.valueOf(dv.getCantidad()));
                lineas.add(new Linea(p, dv.getCantidad(), dv.getSubtotal(), desc, cost));
                bruto = bruto.add(dv.getSubtotal());
                costo = costo.add(cost);
            }
            Object[] ped = pedidos.get(v.getId());
            lista.add(new Boleta(v, ped == null ? null : (Integer) ped[1],
                    ped == null ? "SIN PEDIDO" : (String) ped[2], lineas, bruto, v.getDescuento(),
                    v.getSubtotal(), costo));
        }
        return lista;
    }

    private boolean aplica(Cupon c, Producto p) {
        if (c == null) {
            return true;
        }
        return switch (c.getAlcance()) {
            case "CATEGORIA" -> c.getCategoria() != null && p.getCategoria().getId().equals(c.getCategoria().getId());
            case "PRODUCTO" -> c.getProducto() != null && p.getId().equals(c.getProducto().getId());
            default -> true;
        };
    }

    private BigDecimal sum(List<Boleta> l, Function<Boleta, BigDecimal> f) {
        return l.stream().map(f).reduce(ZERO, BigDecimal::add);
    }

    // Porcentaje con 1 decimal (0 si el divisor es 0)
    private BigDecimal pct(BigDecimal n, BigDecimal d) {
        return d.signum() == 0 ? ZERO : n.multiply(CIEN).divide(d, 1, RoundingMode.HALF_UP);
    }
}