package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.asociaciones;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Asociacion;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DtoAsociacionResponse {
    private Long idAsoci;
    private String nombre;
    private String documento;
    private Integer estado;

    public static DtoAsociacionResponse fromEntity(Asociacion a) {
        return DtoAsociacionResponse.builder()
                .idAsoci(a.getIdAsoci())
                .nombre(a.getNombre())
                .documento(a.getDocumento())
                .estado(a.getEstado())
                .build();
    }
}
