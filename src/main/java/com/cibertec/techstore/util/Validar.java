package com.cibertec.techstore.util;

// Validaciones comunes. Si algo no cumple, lanza IllegalArgumentException
// y el controller lo devuelve como 400 con el mensaje.
public class Validar {

    // Texto obligatorio: quita espacios y falla si queda vacío
    public static String requerido(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " es obligatorio");
        }
        return valor.trim();
    }

    // DNI (8 dígitos) o RUC (11 dígitos)
    public static String documento(String valor) {
        String v = requerido(valor, "El DNI o RUC");
        if (!v.matches("\\d{8}|\\d{11}")) {
            throw new IllegalArgumentException("Ingresa un DNI de 8 dígitos o un RUC de 11 dígitos");
        }
        return v;
    }

    public static String ruc(String valor) {
        String v = requerido(valor, "El RUC");
        if (!v.matches("\\d{11}")) {
            throw new IllegalArgumentException("El RUC debe tener 11 dígitos");
        }
        return v;
    }

    // Teléfono de 9 dígitos (se aceptan espacios, se guardan sin ellos)
    public static String telefono(String valor) {
        String v = requerido(valor, "El teléfono").replace(" ", "");
        if (!v.matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos");
        }
        return v;
    }

    public static String password(String valor) {
        if (valor == null || valor.length() < 8) {
            throw new IllegalArgumentException("La clave debe tener al menos 8 caracteres");
        }
        return valor;
    }
    
    // Texto de búsqueda: null si viene vacío
    public static String busqueda(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }

    // Igual que busqueda, pero "PED-1002" se busca como 1002
    public static String busquedaPedido(String valor) {
        String v = busqueda(valor);
        if (v != null && v.toUpperCase().startsWith("PED-")) {
            v = v.substring(4).trim();
            return v.isEmpty() ? null : v;
        }
        return v;
    }
}