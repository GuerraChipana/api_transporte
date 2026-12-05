package com.example.transporte.vehicular.api_transporte.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidarLogin2FARequest {
    @NotBlank
    private String loginToken;

    @NotBlank
    private String codigo;
}