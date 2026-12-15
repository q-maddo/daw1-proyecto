package com.cibertec.techstore.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cibertec.techstore.dto.CuponDTO;
import com.cibertec.techstore.dto.CuponRequest;
import com.cibertec.techstore.dto.PaginaDTO;
import com.cibertec.techstore.model.Categoria;
import com.cibertec.techstore.model.Cupon;
import com.cibertec.techstore.model.Producto;
import com.cibertec.techstore.repository.CategoriaRepository;
import com.cibertec.techstore.repository.CuponRepository;
import com.cibertec.techstore.repository.ProductoRepository;
import com.cibertec.techstore.repository.VentaRepository;
import com.cibertec.techstore.util.Calculo;
import com.cibertec.techstore.util.Validar;

@Service
public class CuponService {

    private static final List<String> TIPOS = List.of("PORCENTAJE", "MONTO");
    private static final List<String> ALCANCES = List.of("TODO", "CATEGORIA", "PRODUCTO");

    // Línea del carrito ya calculada: producto, importe (sin IGV, sin descuento) y cantidad
    public record Linea(Producto producto, BigDecimal importe, int cantidad) {}

    // Cupón válido y el descuento (sin IGV) que da a este carrito
    public record Aplicado(Cupon cupon, BigDecimal descuento) {}

    @Autowired
    private CuponRepository repo;
    @Autowired
    private VentaRepository ventaRepo;
    @Autowired
    private CategoriaRepository categoriaRepo;
    @Autowired
    private ProductoRepository productoRepo;

    // ================= ADMIN =================

    // vista: ACTIVOS (por defecto) o DESACTIVADOS. "page" empieza en 1.
    public PaginaDTO<CuponDTO> listar(String texto, String vista, int page, int size) {
        boolean activos = !"DESACTIVADOS".equalsIgnoreCase(vista);
        int tam = Math.min(Math.max(1, size), 100);
        Page<Cupon> pagina = repo.buscar(Validar.busqueda(texto), activos, PageRequest.of(Math.max(1, page) - 1, tam));
        return PaginaDTO.de(pagina.map(this::convertir));
    }

    @Transactional
    public CuponDTO crear(CuponRequest r) {
        String codigo = Validar.requerido(r.getCodigo(), "El código").toUpperCase();
        if (!codigo.matches("[A-Z0-9]{3,30}")) {
            throw new IllegalArgumentException("El código usa solo letras y números (3 a 30 caracteres)");
        }
        if (repo.existsByCodigoIgnoreCase(codigo)) {
            throw new IllegalArgumentException("Ya existe el cupón " + codigo);
        }
        String tipo = Validar.requerido(r.getTipo(), "El tipo").toUpperCase();
        if (!TIPOS.contains(tipo)) {
            throw new IllegalArgumentException("El tipo debe ser PORCENTAJE o MONTO");
        }
        BigDecimal valor = r.getValor();
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("El valor debe ser mayor a 0");
        }
        if (tipo.equals("PORCENTAJE") && valor.compareTo(new BigDecimal("90")) > 0) {
            throw new IllegalArgumentException("El porcentaje no puede pasar de 90");
        }
        BigDecimal minimo = r.getMontoMinimo() == null ? BigDecimal.ZERO : r.getMontoMinimo();
        if (minimo.signum() < 0) {
            throw new IllegalArgumentException("La compra mínima no puede ser negativa");
        }
        String alcance = (r.getAlcance() == null || r.getAlcance().isBlank()) ? "TODO" : r.getAlcance().trim().toUpperCase();
        if (!ALCANCES.contains(alcance)) {
            throw new IllegalArgumentException("El alcance debe ser TODO, CATEGORIA o PRODUCTO");
        }
        if (r.getFechaInicio() == null || r.getFechaFin() == null) {
            throw new IllegalArgumentException("Indica la fecha de inicio y la de fin");
        }
        if (r.getFechaFin().isBefore(r.getFechaInicio())) {
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la de inicio");
        }
        int hi = r.getHoraInicio() == null ? 0 : r.getHoraInicio();
        int hf = r.getHoraFin() == null ? 24 : r.getHoraFin();
        if (hi < 0 || hi > 23 || hf < 1 || hf > 24 || hi >= hf) {
            throw new IllegalArgumentException("El horario no es válido (inicio 0-23, fin 1-24, inicio menor al fin)");
        }
        if (r.getUsosMax() == null || r.getUsosMax() < 1) {
            throw new IllegalArgumentException("Los usos máximos deben ser al menos 1");
        }

        Cupon c = new Cupon();
        c.setCodigo(codigo);
        c.setTipo(tipo);
        c.setValor(valor);
        c.setMontoMinimo(minimo);
        c.setAlcance(alcance);
        if (alcance.equals("CATEGORIA")) {
            c.setCategoria(categoriaRepo.findById(r.getCategoriaId() == null ? -1 : r.getCategoriaId())
                .filter(Categoria::getEstado)
                .orElseThrow(() -> new IllegalArgumentException("Elige una categoría activa")));
        }
        if (alcance.equals("PRODUCTO")) {
            Producto p = productoRepo.findById(r.getProductoId() == null ? -1 : r.getProductoId())
                .filter(Producto::getEstado)
                .orElseThrow(() -> new IllegalArgumentException("Elige un producto activo"));
            // Protección de margen: con el descuento, el producto debe seguir vendiéndose sobre su costo
            BigDecimal final_ = tipo.equals("PORCENTAJE")
                    ? p.getPrecioVenta().subtract(p.getPrecioVenta().multiply(valor).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP))
                    : p.getPrecioVenta().subtract(valor);
            if (final_.compareTo(p.getPrecioCompra()) <= 0) {
                throw new IllegalArgumentException("Con este descuento " + p.getNombre() + " se vendería sin margen");
            }
            c.setProducto(p);
        }
        c.setFechaInicio(r.getFechaInicio());
        c.setFechaFin(r.getFechaFin());
        c.setHoraInicio(hi);
        c.setHoraFin(hf);
        c.setDiasSemana(dias(r.getDiasSemana()));
        c.setUsosMax(r.getUsosMax());
        c.setActivo(true);
        return convertir(repo.save(c));
    }

    // Pausar o reactivar (pestaña Desactivados)
    public CuponDTO cambiarEstado(Integer id, boolean activo) {
        Cupon c = repo.findById(id).orElse(null);
        if (c == null) {
            return null;
        }
        c.setActivo(activo);
        return convertir(repo.save(c));
    }

    // ================= USO EN EL CARRITO / PEDIDO =================

    // Valida el cupón contra el carrito y calcula el descuento. Si algo falla, lanza el mensaje para el cliente.
    public Aplicado evaluar(String codigo, List<Linea> lineas) {
        String cod = Validar.requerido(codigo, "El cupón").toUpperCase();
        Cupon c = repo.findByCodigoIgnoreCase(cod)
            .orElseThrow(() -> new IllegalArgumentException("El cupón «" + cod + "» no existe"));

        LocalDateTime ahora = LocalDateTime.now();
        switch (estado(c, ahora.toLocalDate(), ventaRepo.countByIdCupon(c.getId()))) {
            case "DESACTIVADO" -> throw new IllegalArgumentException("Este cupón está pausado");
            case "PROGRAMADO" -> throw new IllegalArgumentException("Este cupón empieza el " + c.getFechaInicio());
            case "VENCIDO" -> throw new IllegalArgumentException("Este cupón venció el " + c.getFechaFin());
            case "AGOTADO" -> throw new IllegalArgumentException("Este cupón ya no tiene usos disponibles");
            default -> { }
        }
        if (!Arrays.asList(c.getDiasSemana().split(",")).contains(String.valueOf(ahora.getDayOfWeek().getValue()))) {
            throw new IllegalArgumentException("Este cupón no vale el día de hoy");
        }
        int hora = ahora.getHour();
        if (hora < c.getHoraInicio() || hora >= c.getHoraFin()) {
            throw new IllegalArgumentException("Solo vale de " + c.getHoraInicio() + ":00 a " + c.getHoraFin() + ":00");
        }

        BigDecimal base = BigDecimal.ZERO;
        BigDecimal elegible = BigDecimal.ZERO;
        BigDecimal costo = BigDecimal.ZERO;
        for (Linea l : lineas) {
            base = base.add(l.importe());
            costo = costo.add(l.producto().getPrecioCompra().multiply(BigDecimal.valueOf(l.cantidad())));
            if (aplica(c, l.producto())) {
                elegible = elegible.add(l.importe());
            }
        }
        if (base.compareTo(c.getMontoMinimo()) < 0) {
            throw new IllegalArgumentException("Compra mínima " + Calculo.conIgv(c.getMontoMinimo()) + " (con IGV)");
        }
        if (elegible.signum() <= 0) {
            throw new IllegalArgumentException("Este cupón no aplica a los productos de tu carrito");
        }
        BigDecimal desc = c.getTipo().equals("PORCENTAJE")
                ? elegible.multiply(c.getValor()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                : c.getValor().min(elegible).setScale(2, RoundingMode.HALF_UP);

        // El margen debe seguir siendo mayor a 0 tras el descuento
        if (base.subtract(desc).compareTo(costo) <= 0) {
            throw new IllegalArgumentException("Este cupón no se puede aplicar a este carrito");
        }
        return new Aplicado(c, desc);
    }

    // Al pagar: el cupón del pedido no debe haberse agotado mientras el pedido estaba pendiente
    public void verificarUsos(Integer idCupon) {
        Cupon c = repo.findById(idCupon).orElse(null);
        if (c != null && ventaRepo.countByIdCupon(idCupon) >= c.getUsosMax()) {
            throw new IllegalArgumentException("El cupón de este pedido ya no tiene usos disponibles");
        }
    }

    // ================= AUXILIARES =================

    private boolean aplica(Cupon c, Producto p) {
        return switch (c.getAlcance()) {
            case "CATEGORIA" -> p.getCategoria().getId().equals(c.getCategoria().getId());
            case "PRODUCTO" -> p.getId().equals(c.getProducto().getId());
            default -> true;
        };
    }

    // DESACTIVADO, PROGRAMADO, VENCIDO, AGOTADO o ACTIVO
    private String estado(Cupon c, LocalDate hoy, long usos) {
        if (!c.getActivo()) return "DESACTIVADO";
        if (hoy.isBefore(c.getFechaInicio())) return "PROGRAMADO";
        if (hoy.isAfter(c.getFechaFin())) return "VENCIDO";
        if (usos >= c.getUsosMax()) return "AGOTADO";
        return "ACTIVO";
    }

    private String dias(String v) {
        if (v == null || v.isBlank()) {
            return "1,2,3,4,5,6,7";
        }
        TreeSet<Integer> set = new TreeSet<>();
        for (String x : v.split(",")) {
            try {
                int n = Integer.parseInt(x.trim());
                if (n < 1 || n > 7) throw new NumberFormatException();
                set.add(n);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Los días van del 1 (lunes) al 7 (domingo)");
            }
        }
        return set.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    private CuponDTO convertir(Cupon c) {
        Integer id = c.getId();
        long usos = ventaRepo.countByIdCupon(id);
        BigDecimal otorgado = ventaRepo.descuentoOtorgado(id);
        BigDecimal gravada = ventaRepo.gravadaPorCupon(id);
        BigDecimal costo = ventaRepo.costoPorCupon(id);

        CuponDTO d = new CuponDTO();
        d.setId(id);
        d.setCodigo(c.getCodigo());
        d.setTipo(c.getTipo());
        d.setValor(c.getValor());
        d.setMontoMinimo(c.getMontoMinimo());
        d.setAlcance(c.getAlcance());
        if (c.getCategoria() != null) {
            d.setCategoriaId(c.getCategoria().getId());
            d.setCategoria(c.getCategoria().getNombre());
        }
        if (c.getProducto() != null) {
            d.setProductoId(c.getProducto().getId());
            d.setProducto(c.getProducto().getNombre());
        }
        d.setFechaInicio(c.getFechaInicio());
        d.setFechaFin(c.getFechaFin());
        d.setHoraInicio(c.getHoraInicio());
        d.setHoraFin(c.getHoraFin());
        d.setDiasSemana(c.getDiasSemana());
        d.setUsosMax(c.getUsosMax());
        d.setUsos(usos);
        d.setActivo(c.getActivo());
        d.setEstado(estado(c, LocalDate.now(), usos));
        d.setDescuentoOtorgado(otorgado);
        d.setVentasBase(gravada.add(otorgado));
        d.setMargen(gravada.signum() > 0
                ? gravada.subtract(costo).multiply(BigDecimal.valueOf(100)).divide(gravada, 0, RoundingMode.HALF_UP).intValue()
                : null);
        return d;
    }
}