package com.example.transporte.vehicular.api_transporte.config.util;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;

/**
 * Utilidad para centralizar la logica de cambio de estado (activar/desactivar).
 * Elimina la duplicacion del mismo bloque en los 6 servicios del dominio.
 */
public final class EstadoHelper {

    private EstadoHelper() {
        // Clase utilitaria, no instanciable
    }

    /**
     * Valida que, al desactivar una entidad, se proporcione el detalle de baja.
     * Aplica el cambio de estado y limpia o asigna el detalle segun corresponda.
     *
     * @param estadoActual Estado actual de la entidad (1=activo, 0=inactivo)
     * @param dto          DTO con el nuevo estado y el detalle de baja opcional
     * @param nombreEntidad Nombre de la entidad para el mensaje de error (ej: "Vehiculo")
     */
    public static void validarCambioEstado(Integer estadoActual, DTOCambioEstado dto, String nombreEntidad) {
        if (estadoActual == 1 && dto.getEstado() == 0 &&
                (dto.getDetalle_baja() == null || dto.getDetalle_baja().isBlank())) {
            throw new NegocioException(
                    "El detalle de baja es obligatorio al desactivar " + nombreEntidad + ".");
        }
    }

    /**
     * Determina el valor de detalle_baja segun el nuevo estado:
     * - Si pasa a inactivo (0): conserva el detalle proporcionado.
     * - Si pasa a activo (1): limpia el detalle (null).
     */
    public static String resolverDetalleBaja(DTOCambioEstado dto) {
        return dto.getEstado() == 0 ? dto.getDetalle_baja() : null;
    }
}
