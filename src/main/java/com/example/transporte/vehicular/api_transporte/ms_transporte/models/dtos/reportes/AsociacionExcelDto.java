package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.asociaciones.DtoAsociacionResponse;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AsociacionExcelDto {

    @ExcelProperty("ID")
    @ColumnWidth(10)
    private Long idAsoci;

    @ExcelProperty("Nombre Asociación")
    @ColumnWidth(40)
    private String nombre;

    @ExcelProperty("RUC / Documento")
    @ColumnWidth(20)
    private String documento;

    @ExcelProperty("Estado")
    @ColumnWidth(15)
    private String estado;

    public static AsociacionExcelDto fromResponseDto(DtoAsociacionResponse a) {
        return AsociacionExcelDto.builder()
                .idAsoci(a.getIdAsoci())
                .nombre(a.getNombre())
                .documento(a.getDocumento() != null ? a.getDocumento() : "-")
                .estado(a.getEstado() != null && a.getEstado() == 1 ? "ACTIVO" : "INACTIVO")
                .build();
    }
}