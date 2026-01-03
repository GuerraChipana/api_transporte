package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.empadronamiento;

import lombok.Data;

@Data
public class DtoEmpadronamientoRequest {
    private Long nEmpadronamiento;
    private Long idVehiculo;
    private Long idAsociacion;

}
