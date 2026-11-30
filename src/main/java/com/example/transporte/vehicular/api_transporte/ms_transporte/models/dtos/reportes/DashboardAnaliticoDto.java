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
    private Long conductoresLicenciaVigente;
    private Long conductoresLicenciaVencida;
    private Long tucsPorVencer30Dias;
    private Long tucsVencidos;
    private Long segurosPorVencer30Dias;
    private Long segurosVencidos;
    private List<DistribucionAsociacionDto> vehiculosPorAsociacion;
    private List<ComparacionModuloDto> comparacionModulos;
    private List<RegistroMensualDto> registrosPorMes;
}
