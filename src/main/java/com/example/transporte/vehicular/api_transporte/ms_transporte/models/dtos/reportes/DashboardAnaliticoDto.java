package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardAnaliticoDto {
    private Long totalRegistros;
    private Long totalActivos;
    private Long totalInactivos;
    private Long tucsPorVencer30Dias;
    private Long segurosPorVencer30Dias;
    private List<DistribucionAsociacionDto> vehiculosPorAsociacion;
}
