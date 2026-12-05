package com.example.transporte.vehicular.api_transporte.twofactor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Verify2FARequest {
    @NotBlank
    @Size(min = 6, max = 6)
    private String codigo;
}