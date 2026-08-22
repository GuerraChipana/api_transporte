package com.example.transporte.vehicular.api_transporte.ms_transporte.controllers;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.comunes.PaginaResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.empadronamiento.DtoEmpadronamientoRequest;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.empadronamiento.DtoEmpadronamientoResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.services.EmpadronamientoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/empadronamientos")
@RequiredArgsConstructor
public class EmpadronamientoController {

    private final EmpadronamientoService empadronamientoService;

    // --- ENDPOINTS PAGINADOS ---

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaginaResponse<DtoEmpadronamientoResponse>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamano) {
        return ResponseEntity.ok(empadronamientoService.listarPaginado(pagina, tamano));
    }

    @GetMapping("/activos")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaginaResponse<DtoEmpadronamientoResponse>> listarActivos(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamano) {
        return ResponseEntity.ok(empadronamientoService.listarActivosPaginado(pagina, tamano));
    }

    @GetMapping("/buscar")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaginaResponse<DtoEmpadronamientoResponse>> buscar(
            @RequestParam String termino,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamano) {
        return ResponseEntity.ok(empadronamientoService.buscarPaginado(termino, pagina, tamano));
    }

    @GetMapping("/estado/{estado}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaginaResponse<DtoEmpadronamientoResponse>> listarPorEstado(
            @PathVariable Integer estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamano) {
        return ResponseEntity.ok(empadronamientoService.listarPorEstadoPaginado(estado, pagina, tamano));
    }

    // --- ENDPOINTS CLÁSICOS ---

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DtoEmpadronamientoResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(empadronamientoService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoEmpadronamientoResponse> crear(@Valid @RequestBody DtoEmpadronamientoRequest dto) {
        return new ResponseEntity<>(empadronamientoService.crearEmpad(dto), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoEmpadronamientoResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody DtoEmpadronamientoRequest dto) {
        return ResponseEntity.ok(empadronamientoService.actualizarEmpad(id, dto));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoEmpadronamientoResponse> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody DTOCambioEstado dto) {
        return ResponseEntity.ok(empadronamientoService.cambiarEstado(id, dto));
    }
}
