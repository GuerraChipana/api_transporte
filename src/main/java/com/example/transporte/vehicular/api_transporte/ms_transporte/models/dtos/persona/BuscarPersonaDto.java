package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona;

import lombok.Data;

@Data
public class BuscarPersonaDto {
    private String dni;
    private String password_consulta; // Password para la API de RENIEC
}