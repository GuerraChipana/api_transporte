package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona;

import lombok.Data;

@Data
public class CambioEstadoPersonaDto {
    private Integer estado; // 1 = Activo, 0 = Inactivo
    private String detalle_baja;
}