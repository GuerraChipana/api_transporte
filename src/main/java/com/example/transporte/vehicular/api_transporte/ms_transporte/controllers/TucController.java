package com.example.transporte.vehicular.api_transporte.ms_transporte.controllers;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.comunes.PaginaResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.tuc.DtoTucRequest;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.tuc.DtoTucResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.services.TucService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tucs")
@RequiredArgsConstructor
public class TucController {

    private final TucService tucServi;

    // --- ENDPOINTS DE PAGINACIÓN ---

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaginaResponse<DtoTucResponse>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamano) {
        return ResponseEntity.ok(tucServi.listarPaginado(pagina, tamano));
    }

    @GetMapping("/activos")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaginaResponse<DtoTucResponse>> listarActivos(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamano) {
        return ResponseEntity.ok(tucServi.listarActivosPaginado(pagina, tamano));
    }

    @GetMapping("/buscar")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaginaResponse<DtoTucResponse>> buscar(
            @RequestParam String termino,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamano) {
        return ResponseEntity.ok(tucServi.buscarPaginado(termino, pagina, tamano));
    }

    @GetMapping("/estado/{estado}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaginaResponse<DtoTucResponse>> listarPorEstado(
            @PathVariable Integer estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamano) {
        return ResponseEntity.ok(tucServi.listarPorEstadoPaginado(estado, pagina, tamano));
    }

    // --- ENDPOINTS CLÁSICOS ---

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DtoTucResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(tucServi.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoTucResponse> crear(@Valid @RequestBody DtoTucRequest dto) {
        return new ResponseEntity<>(tucServi.crearTuc(dto), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoTucResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody DtoTucRequest dto) {
        return ResponseEntity.ok(tucServi.actualizarTuc(id, dto));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoTucResponse> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody DTOCambioEstado dto) {
        return ResponseEntity.ok(tucServi.cambiarEstado(id, dto));
    }
}
