package com.cibertec.techstore.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// Respuestas de la pantalla Reportes. Todos los montos son sin IGV salvo "total" y "igv".
public final class ReporteDTO {

    private ReporteDTO() {
    }

    // Pestaña Resumen: con y sin descuentos
    public record Resumen(int boletas, BigDecimal ventaBruta, BigDecimal descuentos, BigDecimal opGravada,
                          BigDecimal igv, BigDecimal total, BigDecimal costoVentas, BigDecimal ganancia,
                          BigDecimal margen, BigDecimal igvSinDescuento, BigDecimal totalSinDescuento,
                          BigDecimal gananciaSinDescuento, BigDecimal margenSinDescuento) {
    }

    // Pestaña Caja: cierre por método de pago
    public record CajaFila(String metodo, int boletas, BigDecimal ventaBruta, BigDecimal descuentos,
                           BigDecimal total, BigDecimal porcentaje) {
    }

    public record Caja(List<CajaFila> metodos, CajaFila total) {
    }

    // Pestaña Margen: por producto y por categoría
    public record MargenProducto(Integer productoId, String sku, String producto, String categoria, long unidades,
                                 BigDecimal ventaNeta, BigDecimal costo, BigDecimal ganancia, BigDecimal margen) {
    }

    public record MargenCategoria(String categoria, BigDecimal ventaNeta, BigDecimal costo, BigDecimal ganancia,
                                  BigDecimal margen) {
    }

    public record Margen(List<MargenCategoria> categorias, List<MargenProducto> productos) {
    }

    // Pestaña Descuentos: por cupón
    public record DescuentoCupon(String codigo, int usos, BigDecimal ventaBruta, BigDecimal descuento,
                                 BigDecimal ventaNeta, BigDecimal ganancia, BigDecimal margen,
                                 BigDecimal margenSinCupon) {
    }

    public record Descuentos(int boletasConCupon, int boletasTotal, BigDecimal ticketConCupon,
                             BigDecimal ticketSinCupon, BigDecimal costoDescuentos, BigDecimal gananciaConCupon,
                             List<DescuentoCupon> cupones) {
    }

    // Pestaña Auditoría: una fila por boleta. alertaMargen = margen menor a 15%.
    public record AuditoriaFila(Integer ventaId, LocalDateTime fecha, String boleta, Integer pedidoId,
                                String cliente, String cupon, BigDecimal ventaBruta, BigDecimal descuento,
                                BigDecimal ventaNeta, BigDecimal margen, boolean alertaMargen) {
    }

    public record Auditoria(PaginaDTO<AuditoriaFila> pagina, int auditadas, long conCupon, long alertas,
                            BigDecimal descuentoTotal) {
    }

    // Mapa de calor: total cobrado por día (0 = lunes ... 6 = domingo) y hora (0 a 23)
    public record MapaCalor(List<String> dias, List<List<BigDecimal>> montos, BigDecimal total, int boletas,
                            String mejorDia, Integer mejorHora, BigDecimal mejorMonto) {
    }
}