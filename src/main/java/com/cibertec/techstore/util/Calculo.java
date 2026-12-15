package com.cibertec.techstore.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Cálculos compartidos: el IGV y el estado de stock viven aquí para no repetirlos en cada service.
public class Calculo {

    public static final BigDecimal IGV = new BigDecimal("0.18");

    // Solo el impuesto (ej. 4500 -> 810.00)
    public static BigDecimal igv(BigDecimal monto) {
        return monto.multiply(IGV).setScale(2, RoundingMode.HALF_UP);
    }

    // Monto + IGV (ej. 4500 -> 5310.00)
    public static BigDecimal conIgv(BigDecimal monto) {
        return monto.add(igv(monto)).setScale(2, RoundingMode.HALF_UP);
    }

    // AGOTADO, POCO (en o bajo su mínimo) o DISPONIBLE
    public static String estadoStock(int stock, int minimo) {
        return stock == 0 ? "AGOTADO" : stock <= minimo ? "POCO" : "DISPONIBLE";
    }
}