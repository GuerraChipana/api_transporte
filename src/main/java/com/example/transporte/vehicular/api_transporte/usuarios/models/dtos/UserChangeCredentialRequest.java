package com.example.transporte.vehicular.api_transporte.usuarios.models.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UserChangeCredentialRequest {
    @Size(min = 5, max = 50)
    private String usuario;

    @Email
    private String correo;

    @Size(min = 8)
    private String password_actual;

    @Size(min = 8)
    private String password_nueva;

    @Size(min = 8)
    private String confirmacion_password;
}
