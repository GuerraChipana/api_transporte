package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona;

import lombok.Builder;
import lombok.Data;

@Data
@Builder // Esto nos ayuda a crear objetos rápido
public class PropietarioResumenDto {
    private Long id_pers;
    private String dni;
    private String nombreCompleto;
    private String telefono;
}