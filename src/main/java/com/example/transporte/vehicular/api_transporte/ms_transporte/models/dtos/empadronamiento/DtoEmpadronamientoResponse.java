package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.empadronamiento;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Empadronamiento;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DtoEmpadronamientoResponse {

    private Long idEmpa;
    @JsonProperty("numEmpadronamiento")
    private Long numEmpadronamiento;
    private Integer estado;
    // private String detalleBaja;

    // AQUI ESTÁ EL CAMBIO: Usamos objetos en lugar de campos sueltos
    private VehiculoResumen vehiculo;
    private AsociacionResumen asociacion;

    // --- CLASES INTERNAS PARA EL ANIDAMIENTO ---
    @Data
    @Builder
    public static class VehiculoResumen {
        private Long id;
        private String placa;
        private String marca;
        private String imagenUrl;
    }

    @Data
    @Builder
    public static class AsociacionResumen {
        private Long id;
        private String nombre;
        private Integer estado;
    }

    // --- MAPPER ---
    public static DtoEmpadronamientoResponse fromEntity(Empadronamiento e) {
        return DtoEmpadronamientoResponse.builder()
                .idEmpa(e.getIdEmpa())
                .numEmpadronamiento(e.getNumEmpadronamiento())
                .estado(e.getEstado())
                // Construimos el objeto Vehiculo anidado
                .vehiculo(e.getVehiculo() != null ? VehiculoResumen.builder()
                        .id(e.getVehiculo().getIdVehi())
                        .placa(e.getVehiculo().getPlaca())
                        .marca(e.getVehiculo().getMarca())
                        .imagenUrl(e.getVehiculo().getImagen_url())
                        .build() : null)

                // Construimos el objeto Asociacion anidado
                .asociacion(e.getAsociacion() != null ? AsociacionResumen.builder()
                        .id(e.getAsociacion().getIdAsoci())
                        .nombre(e.getAsociacion().getNombre())
                        .estado(e.getAsociacion().getEstado())
                        .build() : null)
                .build();
    }
}
