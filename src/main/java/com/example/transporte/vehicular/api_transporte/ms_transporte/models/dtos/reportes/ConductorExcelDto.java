package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.conductor.DtoConductorResponse;
import lombok.Builder;
import lombok.Data;

import java.util.stream.Collectors;

@Data
@Builder
public class ConductorExcelDto {
        @ExcelProperty("ID")
        @ColumnWidth(10)
        private Long idConduc;

        @ExcelProperty("N° Licencia")
        @ColumnWidth(20)
        private String numLicencia;

        @ExcelProperty("Clase")
        @ColumnWidth(10)
        private String clase;

        @ExcelProperty("Categoría")
        @ColumnWidth(15)
        private String categoria;

        @ExcelProperty("Fecha Emisión")
        @ColumnWidth(15)
        private String fechaDesde;

        @ExcelProperty("Fecha Vencimiento")
        @ColumnWidth(20)
        private String fechaHasta;

        @ExcelProperty("Estado Vigencia")
        @ColumnWidth(20)
        private String estadoVigencia;

        @ExcelProperty("Restricción")
        @ColumnWidth(25)
        private String restriccion;

        @ExcelProperty("DNI Conductor")
        @ColumnWidth(15)
        private String dni;

        @ExcelProperty("Nombres y Apellidos")
        @ColumnWidth(40)
        private String nombreCompleto;

        @ExcelProperty("Vehículos Asignados (Placas)")
        @ColumnWidth(30)
        private String vehiculosPlacas;

        public static ConductorExcelDto fromResponseDto(DtoConductorResponse c) {
                String placas = c.getVehiculosAsignados() != null ? c.getVehiculosAsignados().stream()
                                .map(DtoConductorResponse.VehiculoResumen::getPlaca)
                                .collect(Collectors.joining(", ")) : "Ninguno";

                return ConductorExcelDto.builder()
                                .idConduc(c.getIdConduc())
                                .numLicencia(c.getNumLicencia())
                                .clase(c.getClase())
                                .categoria(c.getCategoria())
                                .fechaDesde(c.getFecha_desde() != null ? c.getFecha_desde().toString() : "-")
                                .fechaHasta(c.getFecha_hasta() != null ? c.getFecha_hasta().toString() : "-")
                                .estadoVigencia(c.getEstadoVigencia())
                                .restriccion(c.getRestriccion())
                                .dni(c.getPersona() != null ? c.getPersona().getDni() : "-")
                                .nombreCompleto(c.getPersona() != null
                                                ? c.getPersona().getNombre() + " " + c.getPersona().getApPaterno() + " "
                                                                + c.getPersona().getApMaterno()
                                                : "-")
                                .vehiculosPlacas(placas)
                                .build();
        }
}