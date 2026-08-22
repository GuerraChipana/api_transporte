package com.example.transporte.vehicular.api_transporte.config;

import com.example.transporte.vehicular.api_transporte.config.exception.ErrorResponse;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
import com.example.transporte.vehicular.api_transporte.config.response.ApiResponse; // <-- IMPORTANTE
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 1. Manejar errores de Logica de Negocio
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
        return new ResponseEntity<>(new ApiResponse<ErrorResponse>(false, error), ex.getStatus());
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

        return new ResponseEntity<>(new ApiResponse<ErrorResponse>(false, error), HttpStatus.NOT_FOUND);
    }

    // 3. Manejar Archivos muy pesados
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleMaxSizeException(MaxUploadSizeExceededException ex,
            HttpServletRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Tamano de archivo excedido")
                .message("El archivo es demasiado grande. El limite permitido es de 20MB.")
                .build();

        return new ResponseEntity<>(new ApiResponse<ErrorResponse>(false, error), HttpStatus.BAD_REQUEST);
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

        return new ResponseEntity<>(new ApiResponse<ErrorResponse>(false, error), HttpStatus.UNAUTHORIZED);
    }

    // 5. Manejar cualquier otro error inesperado — se loguea internamente, mensaje generico al cliente
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleGeneralException(Exception ex, HttpServletRequest request) {
        log.error("Error interno no controlado en [{}]: {}", request.getRequestURI(), ex.getMessage(), ex);
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("Error Interno del Servidor")
                .message("Ocurrio un error inesperado. Por favor contacte al administrador.")
                .build();
        return new ResponseEntity<>(new ApiResponse<ErrorResponse>(false, error), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // 6. Manejar errores de validacion de campos (@Valid)
    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleValidationException(
            org.springframework.web.bind.MethodArgumentNotValidException ex) {

        java.util.List<String> errores = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();

        String mensajeDetallado = String.join(", ", errores);

        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Peticion Incorrecta (Validacion)")
                .message(mensajeDetallado)
                .build();

        return new ResponseEntity<>(new ApiResponse<ErrorResponse>(false, error), HttpStatus.BAD_REQUEST);
    }
}