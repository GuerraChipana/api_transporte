package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiculo;

import lombok.Data;

@Data
public class VehiculoDto {
    // Datos básicos para crear/actualizar
    private String placa;
    private String nTarjeta;
    private String nMotor;
    private String marca;
    private String color;
    private Integer ano_de_compra; // Lo recibimos como Integer y lo convertimos a Year en el servicio

    // IDs de los dueños (Para relacionarlos)
    private Integer propietario1Id; // ID obligatorio
    private Integer propietario2Id; // ID opcional
}