package com.cibertec.techstore.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Cálculos de dinero compartidos. El IGV vive aquí para no repetir el 0.18 en cada service.
public class Calculo {

    public static final BigDecimal IGV = new BigDecimal("0.18");

    // Monto + IGV, con 2 decimales (ej. 4500 -> 5310.00)
    public static BigDecimal conIgv(BigDecimal monto) {
        return monto.add(monto.multiply(IGV)).setScale(2, RoundingMode.HALF_UP);
    }
}