package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.empadronamiento;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class DtoEmpadronamientoRequest {

    @JsonProperty("numEmpadronamiento")
    private Long numEmpadronamiento;

    private Long idVehiculo;
    private Long idAsociacion;
}