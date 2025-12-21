package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos;

import lombok.Data;

@Data
public class DTOCambioEstado {
    private Integer estado; // 1 = Activo, 0 = Inactivo
    private String detalle_baja;
}