package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.comunes;

import org.springframework.data.domain.Page;
import lombok.Data;
import java.util.List;

@Data
public class PaginaResponse<T> {
    private List<T> contenido;
    private int paginaActual;
    private int tamanoPagina;
    private long totalElementos;
    private int totalPaginas;
    private boolean ultimaPagina;

    // Constructor que transforma el Page feo de Spring en algo limpio
    public PaginaResponse(Page<T> page) {
        this.contenido = page.getContent();
        this.paginaActual = page.getNumber();
        this.tamanoPagina = page.getSize();
        this.totalElementos = page.getTotalElements();
        this.totalPaginas = page.getTotalPages();
        this.ultimaPagina = page.isLast();
    }
}