package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiculo;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona.PropietarioResumenDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Persona;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Vehiculo;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VehiculoResponseDto {
        private Long idVehi;
        private String placa;

        @JsonProperty("nTarjeta")
        private String nTarjeta;

        @JsonProperty("nMotor")
        private String nMotor;

        private String marca;
        private String color;
        private Integer anoDeCompra;
        private String imagenUrl;

        private Integer estado;

        // Aquí usamos el DTO resumido, NO la entidad Persona
        private PropietarioResumenDto propietario1;
        private PropietarioResumenDto propietario2;

        // --- MÉTODO ESTÁTICO DE CONVERSIÓN (MAPPER) ---
        // Esto convierte la Entidad gigante -> Response limpio
        public static VehiculoResponseDto fromEntity(Vehiculo v) {
                return VehiculoResponseDto.builder()
                                .idVehi(v.getIdVehi())
                                .placa(v.getPlaca())
                                .nTarjeta(v.getNTarjeta())
                                .nMotor(v.getNMotor())
                                .marca(v.getMarca())
                                .color(v.getColor())
                                // Convertimos Year a Integer para que se vea bien en JSON
                                .anoDeCompra(v.getAno_de_compra().getValue())
                                .imagenUrl(v.getImagen_url())

                                // Mapeamos Propietario 1
                                .propietario1(mapPropietario(v.getPropietario1()))

                                // Mapeamos Propietario 2 (con cuidado por si es null)
                                .propietario2(v.getPropietario2() != null ? mapPropietario(v.getPropietario2()) : null)
                                .estado(v.getEstado())
                                .build();
        }

        private static PropietarioResumenDto mapPropietario(Persona p) {
                return PropietarioResumenDto.builder()
                                .id_pers(p.getIdPers())
                                .dni(p.getDni())
                                .nombreCompleto(formatearNombreSeguro(p))
                                .telefono(p.getTelefono())
                                .build();
        }

        public static String formatearNombreSeguro(Persona p) {
                String nombre = p.getNombre(); // Ej: "Luis Fernando"
                String apPaterno = p.getAp_paterno(); // "Guerra"
                String apMaterno = p.getAp_materno(); // "Chipana"

                String[] nombres = nombre.split(" ");

                String primerNombre = nombres[0]; // Luis
                String inicialSegundoNombre = nombres.length > 1
                                ? nombres[1].charAt(0) + "."
                                : "";

                String inicialApellidoMaterno = apMaterno != null && !apMaterno.isEmpty()
                                ? apMaterno.charAt(0) + "."
                                : "";

                return String.format(
                                "%s %s %s %s",
                                primerNombre,
                                inicialSegundoNombre,
                                apPaterno,
                                inicialApellidoMaterno).trim().replaceAll("\\s+", " ");
        }

}