package com.example.transporte.vehicular.api_transporte.auth.password;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SolicitarCodigoRequest {
    @NotBlank
    @Email
    private String correo;
}