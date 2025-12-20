package com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity;

import lombok.Getter;

@Getter
public enum EstadoVigencia {
    // Definimos la constante Java (Mayúsculas) y el valor real en BD (con espacios)
    NO_VENCIDO("No Vencido"),
    VENCIDO("Vencido");

    private final String dbValue;

    EstadoVigencia(String dbValue) {
        this.dbValue = dbValue;
    }

    // Método para convertir el texto de la BD de vuelta al Enum
    public static EstadoVigencia fromDbValue(String dbValue) {
        for (EstadoVigencia estado : values()) {
            if (estado.dbValue.equalsIgnoreCase(dbValue)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Valor desconocido en base de datos: " + dbValue);
    }
}