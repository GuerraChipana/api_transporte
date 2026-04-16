package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.busqueda;

import java.time.LocalDate;
import java.time.Year;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Empadronamiento;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Persona;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Tuc;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.VehiculoSeguro;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DtoResponseBusquedas {

    private Long numEmpadronamiento;
    private VehiculoResu vehiculo;
    private TucResu tuc;
    private AsociResu asociacion;
    private AseguradoraResu aseguradora;
    private VehiculoSeguroResu vehiculoSeguro;

    // --- CLASES INTERNAS ---

    @Data
    @Builder
    public static class VehiculoResu {
        private String placa;
        private String marca;
        private String color;
        private String imagenUrl;
        private String propietario1;
        private String propietario2;
    }

    @Data
    @Builder
    public static class TucResu {
        private Long numTuc;
        private Year anoTuc;
        private LocalDate fechaVigenciaDesde;
        private String estadoVigencia;
    }

    @Data
    @Builder
    public static class AsociResu {
        private String nombre;
    }

    @Data
    @Builder
    public static class AseguradoraResu {
        private String nombreAseguradora;
    }

    @Data
    @Builder
    public static class VehiculoSeguroResu {
        private String numPoliza;
        private LocalDate fechaVigenciaDesde;
        private LocalDate fechaVigenciaHasta;
        private String estadoVencimiento;
    }

    // --- MAPPER PRINCIPAL ---
    public static DtoResponseBusquedas fromEntity(Empadronamiento e, Tuc tuc, VehiculoSeguro seguro) {
        return DtoResponseBusquedas.builder()
                .numEmpadronamiento(e.getNumEmpadronamiento())

                // Mapeo de Asociación
                .asociacion(e.getAsociacion() != null ? AsociResu.builder()
                        .nombre(e.getAsociacion().getNombre())
                        .build() : null)

                // Mapeo de Vehículo y enmascaramiento de Propietarios
                .vehiculo(e.getVehiculo() != null ? VehiculoResu.builder()
                        .placa(e.getVehiculo().getPlaca())
                        .marca(e.getVehiculo().getMarca())
                        .color(e.getVehiculo().getColor())
                        .imagenUrl(e.getVehiculo().getImagen_url())
                        // Aplicamos el método enmascarar a los objetos Persona
                        .propietario1(enmascararNombre(e.getVehiculo().getPropietario1()))
                        .propietario2(enmascararNombre(e.getVehiculo().getPropietario2()))
                        .build() : null)

                // Mapeo de TUC
                .tuc(tuc != null ? TucResu.builder()
                        .numTuc(tuc.getNumTuc())
                        .anoTuc(tuc.getAnoTuc())
                        .fechaVigenciaDesde(tuc.getFecha_desde())
                        .estadoVigencia(tuc.getEstado_vigencia() != null ? tuc.getEstado_vigencia().getDbValue()
                                : "Desconocido")
                        .build() : null)

                // Mapeo de Aseguradora
                .aseguradora(seguro != null && seguro.getAseguradora() != null ? AseguradoraResu.builder()
                        .nombreAseguradora(seguro.getAseguradora().getAseguradora())
                        .build() : null)

                // Mapeo de Seguro
                .vehiculoSeguro(seguro != null ? VehiculoSeguroResu.builder()
                        .numPoliza(seguro.getNumPoliza())
                        .fechaVigenciaDesde(seguro.getFecha_vigencia_desde())
                        .fechaVigenciaHasta(seguro.getFecha_vigencia_hasta())
                        .estadoVencimiento(seguro.getEstado_vencimiento())
                        .build() : null)

                .build();
    }

    // --- LÓGICA DE ENMASCARAMIENTO (ESTILO YAPE) ---
    private static String enmascararNombre(Persona persona) {
        if (persona == null)
            return null;

        // 1. Obtener solo el PRIMER nombre
        String primerNombre = "";
        if (persona.getNombre() != null && !persona.getNombre().isBlank()) {
            primerNombre = persona.getNombre().trim().split(" ")[0];
        }

        // 2. Obtener las primeras 3 letras del apellido paterno
        String apellidoCorto = "";
        if (persona.getAp_paterno() != null && !persona.getAp_paterno().isBlank()) { // Usamos getAp_paterno() de tu
                                                                                     // entidad
            String ap = persona.getAp_paterno().trim();
            apellidoCorto = ap.length() > 3 ? ap.substring(0, 3) : ap;
        }

        return primerNombre + " " + apellidoCorto + "*"; // Ejemplo: "Luis Gue*"
    }
}