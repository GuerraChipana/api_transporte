package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiSeguros;

import java.time.LocalDate;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.empadronamiento.DtoEmpadronamientoResponse.VehiculoResumen;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.VehiculoSeguro;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DtoVehiSeguResponse {
    private Long id_vehseg;
    private AseguradoraResumen aseguradora;
    private VehiculoResumen vehiculo;
    private String numPoliza;
    private LocalDate fecha_vigencia_desde;
    private LocalDate fecha_vigencia_hasta;
    private String estado_vencimiento;
    private Integer estado;

    @Data
    @Builder
    public static class AseguradoraResumen {
        private Long id;
        private String aseguradora;
        private Integer estado;
    }

    // --- MAPPER ---
    public static DtoVehiSeguResponse fromEntity(VehiculoSeguro e) {
        return DtoVehiSeguResponse.builder()
                .id_vehseg(e.getId_vehseg())
                .aseguradora(e.getAseguradora() != null ? AseguradoraResumen.builder()
                        .id(e.getAseguradora().getIdAseg())
                        .aseguradora(e.getAseguradora().getAseguradora())
                        .estado(e.getAseguradora().getEstado())
                        .build() : null)
                .vehiculo(e.getVehiculo() != null ? VehiculoResumen.builder()
                        .id(e.getVehiculo().getIdVehi())
                        .placa(e.getVehiculo().getPlaca())
                        .marca(e.getVehiculo().getMarca())
                        .imagenUrl(e.getVehiculo().getImagen_url())
                        .build() : null)
                .numPoliza(e.getNumPoliza())
                .fecha_vigencia_desde(e.getFecha_vigencia_desde())
                .fecha_vigencia_hasta(e.getFecha_vigencia_hasta())
                .estado_vencimiento(e.getEstado_vencimiento())
                .estado(e.getEstado())
                .build();
    }

}
