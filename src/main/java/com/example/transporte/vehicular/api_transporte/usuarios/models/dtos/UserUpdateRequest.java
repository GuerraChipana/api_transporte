package com.example.transporte.vehicular.api_transporte.usuarios.models.dtos;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateRequest {
    private String nombre;
    private String apPaterno;
    private String apMaterno;
    private String correo;
    private String usuario;
    private String rol;
}
