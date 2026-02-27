package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.conductor;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Conductor;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DtoConductorResponse {
    private Long idConduc;
    private String numLicencia;
    private LocalDate fecha_desde;
    private LocalDate fecha_hasta;
    private String estadoVigencia;
    private String clase;
    private String categoria;
    private String restriccion;
    private String grupSangre;
    private Integer estado;

    private PersonaResumen persona;
    private List<VehiculoResumen> vehiculosAsignados;

    @Data
    @Builder
    public static class VehiculoResumen {
        private Long idVehi;
        private String placa;
        private String marca;
    }

    @Data
    @Builder
    public static class PersonaResumen {
        private Long idPers;
        private String dni;
        private String nombre;
        private String apPaterno;
        private String apMaterno;
        private String telefono;
    }

    public static DtoConductorResponse fromEntity(Conductor c) {
        return DtoConductorResponse.builder()
                .idConduc(c.getIdConduc())
                .numLicencia(c.getNumLicencia())
                .fecha_desde(c.getFecha_desde())
                .fecha_hasta(c.getFecha_hasta())
                .estadoVigencia(c.getFecha_hasta().isAfter(LocalDate.now()) ? "Vigente" : "No Vigente")
                .clase(c.getClase())
                .categoria(c.getCategoria())
                .restriccion(c.getRestriccion())
                .grupSangre(c.getGrupSangre())
                .estado(c.getEstado())

                .persona(c.getPersona() != null ? PersonaResumen.builder()
                        .idPers(c.getPersona().getIdPers())
                        .dni(c.getPersona().getDni())
                        .nombre(c.getPersona().getNombre())
                        .apPaterno(c.getPersona().getAp_paterno())
                        .apMaterno(c.getPersona().getAp_materno())
                        .telefono(c.getPersona().getTelefono())
                        .build() : null)

                .vehiculosAsignados(c.getVehiculos().stream().map(v -> VehiculoResumen.builder()
                        .idVehi(v.getIdVehi())
                        .placa(v.getPlaca())
                        .marca(v.getMarca())
                        .build()).collect(Collectors.toList()))
                .build();
    }
}
