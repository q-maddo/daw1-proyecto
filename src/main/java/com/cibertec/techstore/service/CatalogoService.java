package com.cibertec.techstore.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.dto.CategoriaCatalogo;
import com.cibertec.techstore.dto.PaginaDTO;
import com.cibertec.techstore.dto.ProductoCatalogo;
import com.cibertec.techstore.dto.ResumenCatalogo;
import com.cibertec.techstore.model.Producto;
import com.cibertec.techstore.repository.CategoriaRepository;
import com.cibertec.techstore.repository.ProductoRepository;
import com.cibertec.techstore.util.Calculo;

@Service
public class CatalogoService {

    @Autowired
    private ProductoRepository repo;

    @Autowired
    private CategoriaRepository categoriaRepo;

    // orden: relevancia (por defecto), precioAsc o precioDesc. "page" empieza en 1.
    public PaginaDTO<ProductoCatalogo> listar(String texto, Integer categoriaId, BigDecimal precioMax,
                                              boolean soloStock, String orden, int page, int size) {
        String t = (texto == null || texto.isBlank()) ? null : texto.trim();
        int pagina = Math.max(1, page) - 1;
        int tam = Math.min(Math.max(1, size), 50);

        Page<Producto> resultado;
        switch (orden) {
            case "relevancia" -> resultado = repo.buscarCatalogoRelevantes(
                    t, categoriaId, precioMax, soloStock, PageRequest.of(pagina, tam));
            case "precioAsc" -> resultado = repo.buscarCatalogo(
                    t, categoriaId, precioMax, soloStock,
                    PageRequest.of(pagina, tam, Sort.by("precioVenta").ascending().and(Sort.by("nombre"))));
            case "precioDesc" -> resultado = repo.buscarCatalogo(
                    t, categoriaId, precioMax, soloStock,
                    PageRequest.of(pagina, tam, Sort.by("precioVenta").descending().and(Sort.by("nombre"))));
            default -> throw new IllegalArgumentException("Orden no válido. Usa relevancia, precioAsc o precioDesc");
        }
        return PaginaDTO.de(resultado.map(this::convertir));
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

    // El stock mínimo no se expone: solo se avisa si queda poco (AGOTADO, POCO o DISPONIBLE)
    private ProductoCatalogo convertir(Producto p) {
        String estadoStock = p.getStock() == 0 ? "AGOTADO"
                : p.getStock() <= p.getStockMinimo() ? "POCO" : "DISPONIBLE";
        return new ProductoCatalogo(p.getId(), p.getCodigoSku(), p.getNombre(),
                p.getCategoria().getId(), p.getCategoria().getNombre(), p.getTipo(),
                p.getDescripcion(), p.getImagenUrl(), p.getPrecioVenta(),
                Calculo.conIgv(p.getPrecioVenta()), p.getStock(), estadoStock);
    }
}