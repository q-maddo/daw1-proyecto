package com.cibertec.techstore.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.model.Kardex;
import com.cibertec.techstore.model.Producto;
import com.cibertec.techstore.model.TipoMovimiento;
import com.cibertec.techstore.model.Usuario;
import com.cibertec.techstore.model.VistaKardex;
import com.cibertec.techstore.repository.KardexRepository;
import com.cibertec.techstore.repository.TipoMovimientoRepository;
import com.cibertec.techstore.repository.VistaKardexRepository;

@Service
public class KardexService {

    @Autowired
    private VistaKardexRepository repo;

    @Autowired
    private KardexRepository kardexRepo;

    @Autowired
    private TipoMovimientoRepository tipoRepo;

    public List<VistaKardex> listar(String sku, LocalDate desde, LocalDate hasta) {
        String skuFiltro = (sku == null || sku.isBlank()) ? null : sku.trim();
        return repo.filtrar(skuFiltro, desde, hasta);
    }

    public VistaKardex buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }

    // Lo llaman CompraService y VentaService dentro de su transacción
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
}