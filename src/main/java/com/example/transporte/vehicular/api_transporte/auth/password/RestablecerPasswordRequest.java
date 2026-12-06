package com.example.transporte.vehicular.api_transporte.auth.password;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RestablecerPasswordRequest {
    @NotBlank
    @Email
    private String correo;

    @NotBlank
    @Size(min = 6, max = 6)
    private String codigo;

    @NotBlank
    @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
    private String passwordNueva;
}