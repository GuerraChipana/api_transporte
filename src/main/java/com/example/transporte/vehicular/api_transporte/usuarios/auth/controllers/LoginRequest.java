package com.example.transporte.vehicular.api_transporte.usuarios.auth.controllers;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
    private String correo;
    private String contrasena;
}
