package com.cibertec.techstore.util;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Convierte el periodo que elige el front en la fecha desde la que se filtra.
// El "hasta" siempre es ahora.
public class Rango {

    public static LocalDateTime desde(String rango) {
        String r = (rango == null || rango.isBlank()) ? "TODO" : rango.trim().toUpperCase();
        LocalDate hoy = LocalDate.now();
        return switch (r) {
            case "HOY" -> hoy.atStartOfDay();
            case "7DIAS" -> hoy.minusDays(6).atStartOfDay();
            case "30DIAS" -> hoy.minusDays(29).atStartOfDay();
            case "MES" -> hoy.withDayOfMonth(1).atStartOfDay();
            case "ANIO" -> hoy.withDayOfYear(1).atStartOfDay();
            case "TODO" -> LocalDate.of(2000, 1, 1).atStartOfDay();
            default -> throw new IllegalArgumentException("Rango no válido. Usa HOY, 7DIAS, 30DIAS, MES, ANIO o TODO");
        };
    }
    
    // Si el usuario eligió fecha "Desde", manda sobre el rango rápido
    public static LocalDateTime desde(String rango, LocalDate desde) {
        return desde != null ? desde.atStartOfDay() : desde(rango);
    }

    // "Hasta" incluye todo ese día. Sin fecha, no hay tope.
    public static LocalDateTime hasta(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            throw new IllegalArgumentException("La fecha Hasta no puede ser anterior a la fecha Desde");
        }
        return hasta == null ? LocalDateTime.of(2999, 12, 31, 0, 0) : hasta.plusDays(1).atStartOfDay();
    }
}