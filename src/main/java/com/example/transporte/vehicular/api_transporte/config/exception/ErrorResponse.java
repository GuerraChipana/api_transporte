package com.example.transporte.vehicular.api_transporte.config.exception;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status; // Ej: 400, 404
    private String error; // Ej: "Bad Request"
    private String message; // Ej: "El DNI ya existe"
    // private String path; // Ej: "/api/usuarios"
}