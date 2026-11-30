package com.example.transporte.vehicular.api_transporte.config.exception.custom;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import lombok.Getter;

@Getter
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class NegocioException extends RuntimeException {

    private HttpStatus status = HttpStatus.BAD_REQUEST;

    // CONSTRUCTOR 1: El que ya tenías (Para cuando quieras especificar el status)
    // Uso: throw new NegocioException("Error raro",
    // HttpStatus.INTERNAL_SERVER_ERROR);
    public NegocioException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    // CONSTRUCTOR 2: EL QUE TE FALTA (Para cuando solo envías mensaje)
    // Uso: throw new NegocioException("El usuario ya existe");
    // Por defecto le pondremos BAD_REQUEST (400) o CONFLICT (409)
    public NegocioException(String message) {
        super(message);
        this.status = HttpStatus.BAD_REQUEST; // <--- Valor por defecto
    }
private Pageable crearPageable(int pagina, int tamano) {

    if (pagina < 0) {
        throw new NegocioException(
            "La página no puede ser negativa",
            HttpStatus.BAD_REQUEST
        );
    }

    if (tamano < 1 || tamano > 100) {
        throw new NegocioException(
            "El tamaño debe estar entre 1 y 100",
            HttpStatus.BAD_REQUEST
        );
    }

    return PageRequest.of(pagina, tamano);
}

    
}