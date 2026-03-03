package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona.PersonaResponseDto;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PersonaExcelDto {
    @ExcelProperty("ID")
    @ColumnWidth(10)
    private Long idPers;

    @ExcelProperty("DNI")
    @ColumnWidth(15)
    private String dni;

    @ExcelProperty("Nombres")
    @ColumnWidth(30)
    private String nombre;

    @ExcelProperty("Apellido Paterno")
    @ColumnWidth(20)
    private String apPaterno;

    @ExcelProperty("Apellido Materno")
    @ColumnWidth(20)
    private String apMaterno;

    @ExcelProperty("Teléfono")
    @ColumnWidth(15)
    private String telefono;

    @ExcelProperty("Correo")
    @ColumnWidth(30)
    private String correo;

    @ExcelProperty("Domicilio")
    @ColumnWidth(40)
    private String domicilio;

    @ExcelProperty("Estado")
    @ColumnWidth(15)
    private String estado;

    public static PersonaExcelDto fromResponseDto(PersonaResponseDto p) {
        return PersonaExcelDto.builder()
                .idPers(p.getIdPers())
                .dni(p.getDni())
                .nombre(p.getNombre())
                .apPaterno(p.getApPaterno())
                .apMaterno(p.getApMaterno())
                .telefono(p.getTelefono() != null ? p.getTelefono() : "-")
                .correo(p.getCorreo() != null ? p.getCorreo() : "-")
                .domicilio(p.getDomicilio() != null ? p.getDomicilio() : "-")
                .estado(p.getEstado() != null && p.getEstado() == 1 ? "ACTIVO" : "INACTIVO")
                .build();
    }
}