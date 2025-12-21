package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiculo;

import lombok.Data;

@Data
public class VehiculoDto {
    private String placa;
    private String nTarjeta;
    private String nMotor;
    private String marca;
    private String color;
    private Integer ano_de_compra;

    // IDs de los propietarios
    private Long propietario1Id; // Obligatorio
    private Long propietario2Id; // Opcional
}