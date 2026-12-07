package com.cibertec.techstore.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.model.VistaKardex;
import com.cibertec.techstore.repository.VistaKardexRepository;

@Service
public class KardexService {

    @Autowired
    private VistaKardexRepository repo;

    public List<VistaKardex> listar(String sku, LocalDate desde, LocalDate hasta) {
        String skuFiltro = (sku == null || sku.isBlank()) ? null : sku.trim();
        return repo.filtrar(skuFiltro, desde, hasta);
    }

    public VistaKardex buscarPorId(Integer id) {
        return repo.findById(id).orElse(null);
    }
}
