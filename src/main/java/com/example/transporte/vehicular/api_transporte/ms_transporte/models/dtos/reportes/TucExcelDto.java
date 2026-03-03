package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.tuc.DtoTucResponse;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TucExcelDto {
    @ExcelProperty("ID")
    @ColumnWidth(10)
    private Long idTuc;

    @ExcelProperty("N° TUC")
    @ColumnWidth(15)
    private String numTuc;

    @ExcelProperty("Año TUC")
    @ColumnWidth(15)
    private String anoTuc;

    @ExcelProperty("Fecha Emisión")
    @ColumnWidth(15)
    private String fechaDesde;

    @ExcelProperty("Fecha Vencimiento")
    @ColumnWidth(20)
    private String fechaHasta;

    @ExcelProperty("Vigencia")
    @ColumnWidth(15)
    private String estadoVigencia;

    @ExcelProperty("N° Padrón")
    @ColumnWidth(15)
    private String numEmpadronamiento;

    @ExcelProperty("Placa Vehículo")
    @ColumnWidth(15)
    private String placaVehiculo;

    @ExcelProperty("Estado Gral.")
    @ColumnWidth(15)
    private String estado;

    public static TucExcelDto fromResponseDto(DtoTucResponse t) {
        return TucExcelDto.builder()
                .idTuc(t.getIdTuc())
                .numTuc(String.valueOf(t.getNumTuc()))
                .anoTuc(t.getAnoTuc() != null ? t.getAnoTuc().toString() : "-")
                .fechaDesde(t.getFechaDesde() != null ? t.getFechaDesde().toString() : "-")
                .fechaHasta(t.getFechaHasta() != null ? t.getFechaHasta().toString() : "-")
                .estadoVigencia(t.getEstadoVigencia())

                // Anidamientos de Empadronamiento
                .numEmpadronamiento(
                        t.getEmpadronamiento() != null ? String.valueOf(t.getEmpadronamiento().getNumEmpadronamiento())
                                : "Sin padrón")

                // Anidamiento de Vehículo (dentro de Empadronamiento)
                .placaVehiculo(t.getEmpadronamiento() != null && t.getEmpadronamiento().getVehiculo() != null
                        ? t.getEmpadronamiento().getVehiculo().getPlaca()
                        : "Sin vehículo")

                .estado(t.getEstado() != null && t.getEstado() == 1 ? "ACTIVO" : "INACTIVO")
                .build();
    }
}