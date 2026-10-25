package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiSeguros.DtoVehiSeguResponse;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VehiSeguroExcelDto {

    @ExcelProperty("ID")
    @ColumnWidth(10)
    private Long idVehSeg;

    @ExcelProperty("N° Póliza")
    @ColumnWidth(25)
    private String numPoliza;

    @ExcelProperty("Aseguradora")
    @ColumnWidth(30)
    private String aseguradora;

    @ExcelProperty("Placa Vehículo")
    @ColumnWidth(15)
    private String placaVehiculo;

    @ExcelProperty("Marca Vehículo")
    @ColumnWidth(20)
    private String marcaVehiculo;

    @ExcelProperty("Vigencia Desde")
    @ColumnWidth(18)
    private String fechaVigenciaDesde;

    @ExcelProperty("Vigencia Hasta")
    @ColumnWidth(18)
    private String fechaVigenciaHasta;

    @ExcelProperty("Estado Vencimiento")
    @ColumnWidth(20)
    private String estadoVencimiento;

    @ExcelProperty("Estado")
    @ColumnWidth(12)
    private String estado;

    // --- MAPPER: Convierte DtoVehiSeguResponse a este DTO plano para Excel ---
    public static VehiSeguroExcelDto fromResponseDto(DtoVehiSeguResponse v) {
        return VehiSeguroExcelDto.builder()
                .idVehSeg(v.getId_vehseg())
                .numPoliza(v.getNumPoliza())
                .aseguradora(v.getAseguradora() != null ? v.getAseguradora().getAseguradora() : "-")
                .placaVehiculo(v.getVehiculo() != null ? v.getVehiculo().getPlaca() : "-")
                .marcaVehiculo(v.getVehiculo() != null ? v.getVehiculo().getMarca() : "-")
                .fechaVigenciaDesde(v.getFecha_vigencia_desde() != null ? v.getFecha_vigencia_desde().toString() : "-")
                .fechaVigenciaHasta(v.getFecha_vigencia_hasta() != null ? v.getFecha_vigencia_hasta().toString() : "-")
                .estadoVencimiento(v.getEstado_vencimiento() != null ? v.getEstado_vencimiento() : "-")
                .estado(v.getEstado() != null && v.getEstado() == 1 ? "ACTIVO" : "INACTIVO")
                .build();
    }
}
