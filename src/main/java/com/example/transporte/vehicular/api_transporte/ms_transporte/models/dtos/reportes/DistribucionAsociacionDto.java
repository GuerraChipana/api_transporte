package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DistribucionAsociacionDto {
    private String asociacion;
    private Long cantidad;
}
