package com.cibertec.techstore.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cibertec.techstore.dto.AlertaDTO;
import com.cibertec.techstore.model.Cupon;
import com.cibertec.techstore.repository.CuponRepository;
import com.cibertec.techstore.repository.PedidoRepository;
import com.cibertec.techstore.repository.ProductoRepository;

// Campana del admin: todo se calcula al momento, no se guarda nada
@Service
public class AlertaService {

    private static final int DIAS_POR_VENCER = 3;

    @Autowired
    private ProductoRepository productoRepo;

    @Autowired
    private PedidoRepository pedidoRepo;

    @Autowired
    private CuponRepository cuponRepo;

    public List<AlertaDTO> listar() {
        List<AlertaDTO> alertas = new ArrayList<>();

        long bajos = productoRepo.contarStockBajo();
        if (bajos > 0) {
            alertas.add(new AlertaDTO("STOCK_BAJO",
                    bajos + (bajos == 1 ? " producto en o bajo su stock mínimo" : " productos en o bajo su stock mínimo"),
                    bajos, "PRODUCTOS"));
        }

        long pendientes = 0;
        for (Object[] f : pedidoRepo.conteoGlobalPorEstado()) {
            if ("PENDIENTE".equals(f[0])) {
                pendientes = ((Number) f[1]).longValue();
            }
        }
        if (pendientes > 0) {
            alertas.add(new AlertaDTO("PEDIDOS_PENDIENTES",
                    pendientes + (pendientes == 1 ? " pedido pendiente de pago" : " pedidos pendientes de pago"),
                    pendientes, "PEDIDOS"));
        }

        LocalDate hoy = LocalDate.now();
        for (Cupon c : cuponRepo.findByActivoTrueAndFechaFinBetween(hoy, hoy.plusDays(DIAS_POR_VENCER))) {
            alertas.add(new AlertaDTO("CUPON_POR_VENCER",
                    "El cupón " + c.getCodigo() + " vence el " + c.getFechaFin(), 1L, "PROMOCIONES"));
        }
        return alertas;
    }
}