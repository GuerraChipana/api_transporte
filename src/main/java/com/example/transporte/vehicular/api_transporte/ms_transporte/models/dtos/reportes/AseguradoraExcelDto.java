package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.aseguradora.DtoAseguradaResponse;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AseguradoraExcelDto {

    @ExcelProperty("ID")
    @ColumnWidth(10)
    private Long idAseg;

    @ExcelProperty("Nombre Aseguradora")
    @ColumnWidth(40)
    private String nombre;

    @ExcelProperty("Estado")
    @ColumnWidth(15)
    private String estado;

    public static AseguradoraExcelDto fromResponseDto(DtoAseguradaResponse a) {
        return AseguradoraExcelDto.builder()
                .idAseg(a.getIdAseg())
                .nombre(a.getAseguradora())
                .estado(a.getEstado() != null && a.getEstado() == 1 ? "ACTIVO" : "INACTIVO")
                .build();
    }

}
