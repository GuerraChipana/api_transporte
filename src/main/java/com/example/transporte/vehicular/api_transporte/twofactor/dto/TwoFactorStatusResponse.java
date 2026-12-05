package com.example.transporte.vehicular.api_transporte.twofactor.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TwoFactorStatusResponse {
    private boolean activo;
    private long codigosRespaldoRestantes;
}