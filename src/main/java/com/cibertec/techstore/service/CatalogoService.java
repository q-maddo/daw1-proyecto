package com.cibertec.techstore.service;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.dto.CategoriaCatalogo;
import com.cibertec.techstore.dto.MarcaCatalogo;
import com.cibertec.techstore.dto.PaginaCatalogo;
import com.cibertec.techstore.dto.ProductoCatalogo;
import com.cibertec.techstore.dto.ResumenCatalogo;
import com.cibertec.techstore.model.Categoria;
import com.cibertec.techstore.model.Producto;
import com.cibertec.techstore.repository.CategoriaRepository;
import com.cibertec.techstore.repository.ProductoRepository;
import com.cibertec.techstore.util.Calculo;

@Service
public class CatalogoService {

    private static final List<String> ORDENES = List.of("relevancia", "precioAsc", "precioDesc", "nombre");

    private record Hallado(Producto p, double puntaje) {}

    @Autowired
    private ProductoRepository repo;

    @Autowired
    private CategoriaRepository categoriaRepo;

    // orden: relevancia (por defecto), precioAsc, precioDesc o nombre. "page" empieza en 1.
    // precioMin y precioMax son CON IGV (lo que ve el cliente). "marcas" puede traer varias.
    public PaginaCatalogo listar(String texto, Integer categoriaId, List<String> marcas,
                                 BigDecimal precioMin, BigDecimal precioMax, String orden, int page, int size) {
        String o = (orden == null || orden.isBlank()) ? "relevancia" : orden.trim();
        if (!ORDENES.contains(o)) {
            throw new IllegalArgumentException("Orden no válido. Usa relevancia, precioAsc, precioDesc o nombre");
        }
        if (precioMin != null && precioMax != null && precioMin.compareTo(precioMax) > 0) {
            throw new IllegalArgumentException("El precio mínimo no puede superar al máximo");
        }

        Map<Integer, Long> vendidos = new HashMap<>();
        for (Object[] f : repo.vendidosPorProducto()) {
            vendidos.put((Integer) f[0], ((Number) f[1]).longValue());
        }

        // 1) búsqueda de texto
        List<Producto> visibles = repo.visibles();
        List<String> tokens = tokens(texto);
        List<Hallado> base = new ArrayList<>();
        for (Producto p : visibles) {
            Double s = puntaje(p, tokens);
            if (s != null) {
                base.add(new Hallado(p, s));
            }
        }

        // 2) rango de precio (con IGV)
        List<Hallado> enRango = base.stream().filter(h -> {
            BigDecimal pr = Calculo.conIgv(h.p().getPrecioVenta());
            return (precioMin == null || pr.compareTo(precioMin) >= 0)
                && (precioMax == null || pr.compareTo(precioMax) <= 0);
        }).toList();

        // Coincidencias por categoría (ignora el filtro de categoría para poder cambiar de una a otra)
        Map<Integer, Long> porCat = enRango.stream()
            .collect(Collectors.groupingBy(h -> h.p().getCategoria().getId(), Collectors.counting()));
        List<CategoriaCatalogo> categorias = visibles.stream().map(Producto::getCategoria)
            .collect(Collectors.toMap(Categoria::getId, Categoria::getNombre, (a, b) -> a)).entrySet().stream()
            .sorted(Map.Entry.comparingByValue())
            .map(e -> new CategoriaCatalogo(e.getKey(), e.getValue(), porCat.getOrDefault(e.getKey(), 0L)))
            .toList();

        // 3) categoría
        List<Hallado> enCat = enRango.stream()
            .filter(h -> categoriaId == null || h.p().getCategoria().getId().equals(categoriaId)).toList();

        // Marcas disponibles (ignora el filtro de marca)
        Map<String, Long> porMarca = enCat.stream()
            .collect(Collectors.groupingBy(h -> h.p().getMarca(), TreeMap::new, Collectors.counting()));
        List<MarcaCatalogo> listaMarcas = porMarca.entrySet().stream()
            .map(e -> new MarcaCatalogo(e.getKey(), e.getValue())).toList();

        // 4) marca
        Set<String> sel = new HashSet<>();
        if (marcas != null) {
            marcas.forEach(m -> sel.add(m.trim().toLowerCase()));
        }
        List<Hallado> finales = new ArrayList<>(enCat.stream()
            .filter(h -> sel.isEmpty() || sel.contains(h.p().getMarca().toLowerCase())).toList());

        // 5) orden
        Comparator<Hallado> cmp = switch (o) {
            case "precioAsc" -> Comparator.comparing((Hallado h) -> h.p().getPrecioVenta())
                .thenComparing(h -> h.p().getNombre());
            case "precioDesc" -> Comparator.comparing((Hallado h) -> h.p().getPrecioVenta()).reversed()
                .thenComparing(h -> h.p().getNombre());
            case "nombre" -> Comparator.comparing((Hallado h) -> h.p().getNombre());
            default -> Comparator.comparingDouble(Hallado::puntaje).reversed()
                .thenComparing(Comparator.comparingLong((Hallado h) -> vendidos.getOrDefault(h.p().getId(), 0L)).reversed())
                .thenComparing(h -> h.p().getNombre());
        };
        finales.sort(cmp);

        // 6) página
        int tam = Math.min(Math.max(1, size), 50);
        int pagina = Math.max(1, page);
        int desde = Math.min((pagina - 1) * tam, finales.size());
        int hasta = Math.min(desde + tam, finales.size());
        List<ProductoCatalogo> contenido = finales.subList(desde, hasta).stream()
            .map(h -> convertir(h.p())).toList();
        return new PaginaCatalogo(contenido, pagina, tam, finales.size(), categorias, listaMarcas);
    }

    public ResumenCatalogo resumen() {
        return repo.resumenCatalogo();
    }

    public List<CategoriaCatalogo> categorias() {
        return categoriaRepo.categoriasConConteo();
    }

    // Solo si el producto y su categoría están activos
    public ProductoCatalogo buscarPorId(Integer id) {
        return repo.findById(id)
                .filter(p -> p.getEstado() && p.getCategoria().getEstado())
                .map(this::convertir)
                .orElse(null);
    }

    // Devuelve null si el producto no existe o está oculto
    public List<ProductoCatalogo> relacionados(Integer id, int limite) {
        Producto p = repo.findById(id)
                .filter(x -> x.getEstado() && x.getCategoria().getEstado())
                .orElse(null);
        if (p == null) {
            return null;
        }
        int tam = Math.min(Math.max(1, limite), 12);
        return repo.relacionados(id, p.getCategoria().getId(), PageRequest.of(0, tam))
                .stream().map(this::convertir).toList();
    }

    // ================= BÚSQUEDA TOLERANTE =================

    // Sin tildes y en minúsculas
    private String norm(String t) {
        return Normalizer.normalize(t == null ? "" : t.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    // Quita el plural: "laptops" -> "laptop", "monitores" -> "monitor"
    private String stem(String w) {
        return w.length() > 4 ? w.replaceAll("(es|s)$", "") : w.replaceAll("s$", "");
    }

    private List<String> tokens(String texto) {
        List<String> r = new ArrayList<>();
        if (texto == null || texto.isBlank()) {
            return r;
        }
        for (String t : norm(texto).split("[^a-z0-9]+")) {
            if (!t.isEmpty()) {
                r.add(stem(t));
            }
        }
        return r;
    }

    // Texto donde se busca: nombre, marca, SKU, categoría, descripción y sinónimos
    private String pajar(Producto p) {
        String n = norm(p.getNombre() + " " + p.getMarca() + " " + p.getCodigoSku() + " "
                + p.getCategoria().getNombre() + " " + (p.getDescripcion() == null ? "" : p.getDescripcion()));
        StringBuilder x = new StringBuilder();
        if (p.getCodigoSku().startsWith("LAP")) x.append(" laptop notebook computadora computador portatil pc");
        if ("SOFTWARE".equals(p.getTipo())) x.append(" software licencia programa digital");
        if (n.contains("mouse")) x.append(" raton periferico accesorio");
        if (n.contains("teclado")) x.append(" periferico accesorio");
        if (n.contains("monitor")) x.append(" pantalla display");
        if (n.contains("audifono")) x.append(" auriculares headset cascos audio");
        if (n.contains("ssd") || n.contains("disco")) x.append(" almacenamiento memoria disco");
        if (n.contains("router")) x.append(" wifi internet red redes");
        if (n.contains("webcam")) x.append(" camara video");
        if (n.contains("antivirus") || n.contains("eset") || n.contains("kaspersky")) x.append(" antivirus seguridad proteccion");
        return n + x;
    }

    // null = no coincide. Mayor puntaje = más relevante (coincidir en el nombre vale más).
    private Double puntaje(Producto p, List<String> tokens) {
        if (tokens.isEmpty()) {
            return 0.0;
        }
        String pajar = pajar(p);
        String nombre = norm(p.getNombre());
        String[] palabras = pajar.split("[^a-z0-9]+");
        double sc = 0;
        for (String t : tokens) {
            boolean prefijo = false;
            for (String w : palabras) {
                if (w.startsWith(t)) {
                    prefijo = true;
                    break;
                }
            }
            if (prefijo) {
                sc += nombre.contains(t) ? 3 : 1;
            } else if (pajar.contains(t)) {
                sc += 0.5;
            } else {
                return null;
            }
        }
        return sc;
    }

    // El stock mínimo no se expone: solo se avisa si queda poco (AGOTADO, POCO o DISPONIBLE)
    private ProductoCatalogo convertir(Producto p) {
        return new ProductoCatalogo(p.getId(), p.getCodigoSku(), p.getNombre(), p.getMarca(),
                p.getCategoria().getId(), p.getCategoria().getNombre(), p.getTipo(),
                p.getDescripcion(), p.getImagenUrl(), p.getPrecioVenta(),
                Calculo.conIgv(p.getPrecioVenta()), p.getStock(),
                Calculo.estadoStock(p.getStock(), p.getStockMinimo()));
    }
}