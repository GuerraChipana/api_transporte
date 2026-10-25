package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardResumenDto {
    private Long totalVehiculosActiv;
    private Long totalConductoresActiv;
    private Long totalAsociacionesActiv;
    private Long totalAseguradorasActiv;
    private Long totalTucsActiv;
    private Long totalPersonasActiv;
    private Long totalEmpadronamientosActiv;
    private Long totalVehiculosSegurosActiv;

}