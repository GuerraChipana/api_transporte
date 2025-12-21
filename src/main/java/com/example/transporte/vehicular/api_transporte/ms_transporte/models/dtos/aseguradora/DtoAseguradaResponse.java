package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.aseguradora;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Aseguradora;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class DtoAseguradaResponse {

    private Long idAseg;
    private String aseguradora;
    private Integer estado;

    public static DtoAseguradaResponse fromEntity(Aseguradora a) {
        return DtoAseguradaResponse.builder()
                .idAseg(a.getIdAseg())
                .aseguradora(a.getAseguradora())
                .estado(a.getEstado())
                .build();
    }
}
