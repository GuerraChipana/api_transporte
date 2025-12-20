package com.example.transporte.vehicular.api_transporte.usuarios.models.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UserCreateRequest {
    @NotBlank
    @Size(min = 2, max = 50)
    private String nombre;

    @NotBlank
    private String apPaterno;

    @NotBlank
    private String apMaterno;

    @NotBlank
    @Size(min = 8, max = 8)
    private String dni;

    @NotBlank
    @Email
    private String correo;

    @NotBlank
    @Size(min = 4, max = 30)
    private String usuario;

    @NotBlank
    @Size(min = 8)
    private String contrasena;

    @NotNull
    private String rol;

}