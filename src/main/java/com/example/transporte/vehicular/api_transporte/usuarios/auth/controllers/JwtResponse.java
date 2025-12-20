package com.example.transporte.vehicular.api_transporte.usuarios.auth.controllers;

import lombok.Data;

@Data
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private String usuario;  // <--- Nuevo
    private String correo;   // <--- Nuevo
    private String rol;      // <--- Nuevo

    // Constructor actualizado
    public JwtResponse(String token, String usuario, String correo, String rol) {
        this.token = token;
        this.usuario = usuario;
        this.correo = correo;
        this.rol = rol;
    }
}