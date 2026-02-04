package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.tuc;

import java.time.LocalDate;
import java.time.Year;
import lombok.Data;

@Data
public class DtoTucRequest {

    private Long numTuc;

    private Year anoTuc;
    private Long idEmpa;
    private LocalDate fecha_desde;
}