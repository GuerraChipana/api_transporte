package com.example.transporte.vehicular.api_transporte.config.util;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.comunes.PaginaResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.function.Function;

/**
 * Utilidad para centralizar la construccion de respuestas paginadas.
 * Elimina la duplicacion de los mismos 3-4 pasos en los 4 servicios con
 * paginacion.
 */
public final class PaginacionHelper {

    private PaginacionHelper() {
        // Clase utilitaria, no instanciable
    }

    /**
     * Construye un PageRequest estandarizado con ordenamiento ascendente.
     *
     * @param pagina    Numero de pagina (0-indexed)
     * @param tamano    Cantidad de elementos por pagina
     * @param campoSort Nombre del campo JPA por el que ordenar (ej: "idVehi")
     */
    public static PageRequest pageRequest(int pagina, int tamano, String campoSort) {
        PaginacionUtil.validar(pagina, tamano);
        return PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, campoSort));
    }

    /**
     * Convierte una Page<E> en PaginaResponse<D> aplicando la funcion de mapeo.
     *
     * @param pagina Resultado paginado de JPA
     * @param mapper Funcion de conversion de entidad a DTO
     * @param <E>    Tipo de entidad
     * @param <D>    Tipo de DTO de respuesta
     */
    public static <E, D> PaginaResponse<D> toPaginaResponse(Page<E> pagina, Function<E, D> mapper) {
        return new PaginaResponse<>(pagina.map(mapper));
    }
}
