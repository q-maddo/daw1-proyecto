package com.cibertec.techstore.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Body de POST /api/clientes (Directorio > Clientes > Nuevo cliente).
// Si crearCuenta = true, tambien se crea su usuario de acceso (rol CLIENTE).
@Getter
@Setter
@NoArgsConstructor
public class ClienteRequest {
    private String dniRuc;
    private String nombres;
    private String apellidos;
    private String telefono;
    private Boolean crearCuenta;   // interruptor opcional
    private String username;       // solo si crearCuenta = true
    private String password;       // solo si crearCuenta = true (min. 8)
}