package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.tuc;

import java.time.LocalDate;
import java.time.Year;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.empadronamiento.DtoEmpadronamientoResponse.VehiculoResumen;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Tuc;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DtoTucResponse {
    private long idTuc;
    private long numTuc;

    private Year anoTuc;
    private EmpadronamientoResumen empadronamiento;

    private LocalDate fechaDesde;
    private LocalDate fechaHasta;
    private String estadoVigencia;
    private Integer estado;

    @Data
    @Builder
    public static class EmpadronamientoResumen {
        private long idEmpa;
        private long numEmpadronamiento;
        private int estado;
        private VehiculoResumen vehiculo;
    }

    // -- MAPPER ==
    public static DtoTucResponse fromEntity(Tuc e) {
        return DtoTucResponse.builder()
                .idTuc(e.getIdTuc())
                .numTuc(e.getNumTuc())
                .anoTuc(e.getAnoTuc())

                // Mapeo de fechas y estado
                .fechaDesde(e.getFecha_desde())
                .fechaHasta(e.getFecha_hasta())
                .estadoVigencia(e.getEstado_vigencia() != null ? e.getEstado_vigencia().getDbValue() : null)
                .estado(e.getEstado())

                .empadronamiento(e.getEmpadronamiento() != null ? EmpadronamientoResumen.builder()
                        .idEmpa(e.getEmpadronamiento().getIdEmpa())
                        .numEmpadronamiento(e.getEmpadronamiento().getNumEmpadronamiento())
                        .estado(e.getEmpadronamiento().getEstado())
                        .vehiculo(e.getEmpadronamiento().getVehiculo() != null ? VehiculoResumen.builder()
                                .id(e.getEmpadronamiento().getVehiculo().getIdVehi())
                                .placa(e.getEmpadronamiento().getVehiculo().getPlaca())
                                .marca(e.getEmpadronamiento().getVehiculo().getMarca())
                                .imagenUrl(e.getEmpadronamiento().getVehiculo().getImagen_url())
                                .build() : null)
                        .build() : null)
                .build();
    }
}
