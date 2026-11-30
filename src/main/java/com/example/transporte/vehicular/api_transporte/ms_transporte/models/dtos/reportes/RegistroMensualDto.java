package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RegistroMensualDto {
    private String periodo;
    private Long cantidad;
}
