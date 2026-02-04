package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiSeguros;

import lombok.Data;
import java.time.LocalDate;

@Data
public class DtoVehiSeguResquest {
    private Long idAseguradora;
    private Long idVehiculo;
    private String numPoliza;
    private LocalDate fecha_vigencia_desde;
    private LocalDate fecha_vigencia_hasta;
}