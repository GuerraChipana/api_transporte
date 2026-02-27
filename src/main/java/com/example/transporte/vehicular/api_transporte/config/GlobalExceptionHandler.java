package com.example.transporte.vehicular.api_transporte.config;

import com.example.transporte.vehicular.api_transporte.config.exception.ErrorResponse;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
import com.example.transporte.vehicular.api_transporte.config.response.ApiResponse; // <-- IMPORTANTE
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. Manejar errores de Lógica de Negocio
    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleNegocioException(NegocioException ex,
            HttpServletRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(ex.getStatus().value())
                .error(ex.getStatus().getReasonPhrase())
                .message(ex.getMessage())
                .build();

        // Envolvemos con success = false
        return new ResponseEntity<>(new ApiResponse<>(false, error), ex.getStatus());
    }

    // 2. Manejar error cuando no encuentran algo
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleNotFoundException(RecursoNoEncontradoException ex,
            HttpServletRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.NOT_FOUND.value())
                .error("Recurso No Encontrado")
                .message(ex.getMessage())
                .build();

        return new ResponseEntity<>(new ApiResponse<>(false, error), HttpStatus.NOT_FOUND);
    }

    // 3. Manejar Archivos muy pesados
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleMaxSizeException(MaxUploadSizeExceededException ex,
            HttpServletRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Tamaño de archivo excedido")
                .message("El archivo es demasiado grande. El límite permitido es de 20MB.")
                .build();

        return new ResponseEntity<>(new ApiResponse<>(false, error), HttpStatus.BAD_REQUEST);
    }

    // 4. Manejar cuenta deshabilitada
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleDisabledException(DisabledException ex,
            HttpServletRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.UNAUTHORIZED.value())
                .error("Unauthorized")
                .message("Contacte al soporte")
                .build();

        return new ResponseEntity<>(new ApiResponse<>(false, error), HttpStatus.UNAUTHORIZED);
    }

    // 5. Manejar cualquier otro error inesperado (Bugs)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleGeneralException(Exception ex, HttpServletRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("Error Interno del Servidor")
                .message(ex.getMessage())
                .build();

        return new ResponseEntity<>(new ApiResponse<>(false, error), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}