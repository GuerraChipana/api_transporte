package com.example.transporte.vehicular.api_transporte.usuarios.models.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;



@Getter
@Setter
public class UserChangeStatusRequest {

    @NotNull
    @Min(0)
    @Max(1)
    private Integer estado;

    @Size(min = 10, max = 400)
    private String detalle_baja;

}
