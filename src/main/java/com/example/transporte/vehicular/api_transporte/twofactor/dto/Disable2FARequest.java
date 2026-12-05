package com.example.transporte.vehicular.api_transporte.twofactor.dto;

import lombok.Getter;
import lombok.Setter;

// Validación "al menos uno de los dos" se hace en el service,
// porque el usuario elige con cuál confirmar (contraseña o código).
@Getter
@Setter
public class Disable2FARequest {
    private String password;
    private String codigo;
}
