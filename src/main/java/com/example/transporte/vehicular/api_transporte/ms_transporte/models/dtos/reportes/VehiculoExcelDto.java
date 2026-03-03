package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiculo.VehiculoResponseDto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VehiculoExcelDto {

    // @ExcelProperty define el nombre exacto de la columna en la primera fila
    // @ColumnWidth define el ancho de la columna para que se lea bien

    @ExcelProperty("ID")
    private Long idVehi;

    @ExcelProperty("Placa")
    @ColumnWidth(15)
    private String placa;

    @ExcelProperty("Marca")
    @ColumnWidth(20)
    private String marca;

    @ExcelProperty("Color")
    @ColumnWidth(15)
    private String color;

    @ExcelProperty("Año Compra")
    @ColumnWidth(15)
    private Integer anoDeCompra;

    @ExcelProperty("N° Tarjeta")
    @ColumnWidth(20)
    private String nTarjeta;

    @ExcelProperty("N° Motor")
    @ColumnWidth(20)
    private String nMotor;

    @ExcelProperty("Estado")
    @ColumnWidth(15)
    private String estado;

    // --- APLANAMOS AL PROPIETARIO 1 ---
    @ExcelProperty("DNI Prop. 1")
    @ColumnWidth(15)
    private String dniProp1;

    @ExcelProperty("Nombre Propietario 1")
    @ColumnWidth(35)
    private String nombreProp1;

    // --- APLANAMOS AL PROPIETARIO 2 ---
    @ExcelProperty("DNI Prop. 2")
    @ColumnWidth(15)
    private String dniProp2;

    @ExcelProperty("Nombre Propietario 2")
    @ColumnWidth(35)
    private String nombreProp2;

    // --- MAPPER: Convierte tu ResponseDTO normal a este DTO Plano para Excel ---
    public static VehiculoExcelDto fromResponseDto(VehiculoResponseDto v) {
        return VehiculoExcelDto.builder()
                .idVehi(v.getIdVehi())
                .placa(v.getPlaca())
                .marca(v.getMarca())
                .color(v.getColor())
                .anoDeCompra(v.getAnoDeCompra())
                .nTarjeta(v.getNTarjeta())
                .nMotor(v.getNMotor())
                .estado(v.getEstado() != null && v.getEstado() == 1 ? "ACTIVO" : "INACTIVO")

                // Extraemos los datos del Propietario 1 (Validando que no sea null)
                .dniProp1(v.getPropietario1() != null ? v.getPropietario1().getDni() : "-")
                .nombreProp1(v.getPropietario1() != null ? v.getPropietario1().getNombreCompleto() : "-")

                // Extraemos los datos del Propietario 2 (Validando que no sea null)
                .dniProp2(v.getPropietario2() != null ? v.getPropietario2().getDni() : "-")
                .nombreProp2(v.getPropietario2() != null ? v.getPropietario2().getNombreCompleto() : "-")
                .build();
    }
}