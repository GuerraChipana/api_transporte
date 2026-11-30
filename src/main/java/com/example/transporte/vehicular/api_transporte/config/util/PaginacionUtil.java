package com.example.transporte.vehicular.api_transporte.config.util;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;

public final class PaginacionUtil {

    private static final int TAMANO_MAXIMO = 100;

    private PaginacionUtil() {
    }

    public static void validar(int pagina, int tamano) {

        if (pagina < 0) {
            throw new NegocioException(
                "El número de página no puede ser negativo."
            );
        }

        if (tamano < 1 || tamano > TAMANO_MAXIMO) {
            throw new NegocioException(
                "El tamaño de página debe estar entre 1 y 100."
            );
        }
    }
}