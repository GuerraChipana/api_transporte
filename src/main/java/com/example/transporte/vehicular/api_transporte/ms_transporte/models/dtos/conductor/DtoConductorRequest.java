package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.conductor;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
public class DtoConductorRequest {
    private Long idPers ;
    private String numLicencia;
    private LocalDate fecha_desde;
    private LocalDate fecha_hasta;
    private String categoria;
    private String restriccion;
    private String grupSangre;

    // NUEVO CAMPO: Lista de IDs de vehículos [1, 5, 20]
    // Puede ser null si no se asignan vehículos al principio
    private List<Long> vehiculos;
}
