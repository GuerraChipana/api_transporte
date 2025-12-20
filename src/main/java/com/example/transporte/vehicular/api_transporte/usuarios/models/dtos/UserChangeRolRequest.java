package com.example.transporte.vehicular.api_transporte.usuarios.models.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class UserChangeRolRequest {
    @NotBlank
    private String rol;

}
