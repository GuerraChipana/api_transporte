package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.empadronamiento.DtoEmpadronamientoResponse;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EmpadronamientoExcelDto {
    @ExcelProperty("ID")
    @ColumnWidth(10)
    private Long idEmpa;

    @ExcelProperty("N° Empadronamiento")
    @ColumnWidth(25)
    private String numEmpadronamiento;

    @ExcelProperty("Placa Vehículo")
    @ColumnWidth(20)
    private String placaVehiculo;

    @ExcelProperty("Marca Vehículo")
    @ColumnWidth(20)
    private String marcaVehiculo;

    @ExcelProperty("Asociación")
    @ColumnWidth(35)
    private String nombreAsociacion;

    @ExcelProperty("Estado Padrón")
    @ColumnWidth(15)
    private String estado;

    public static EmpadronamientoExcelDto fromResponseDto(DtoEmpadronamientoResponse e) {
        return EmpadronamientoExcelDto.builder()
                .idEmpa(e.getIdEmpa())
                .numEmpadronamiento(String.valueOf(e.getNumEmpadronamiento()))

                .placaVehiculo(e.getVehiculo() != null ? e.getVehiculo().getPlaca() : "-")
                .marcaVehiculo(e.getVehiculo() != null ? e.getVehiculo().getMarca() : "-")

                .nombreAsociacion(e.getAsociacion() != null ? e.getAsociacion().getNombre() : "Independiente")

                .estado(e.getEstado() != null && e.getEstado() == 1 ? "ACTIVO" : "INACTIVO")
                .build();
    }
}