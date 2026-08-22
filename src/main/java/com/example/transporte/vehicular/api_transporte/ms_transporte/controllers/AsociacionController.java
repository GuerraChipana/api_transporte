package com.example.transporte.vehicular.api_transporte.ms_transporte.controllers;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.asociaciones.DtoAsociacion;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.asociaciones.DtoAsociacionResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.services.AsociacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/asociaciones")
@RequiredArgsConstructor
public class AsociacionController {

    private final AsociacionService asociacionService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<DtoAsociacionResponse>> listar() {
        return ResponseEntity.ok(asociacionService.listar());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DtoAsociacionResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(asociacionService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoAsociacionResponse> crear(@Valid @RequestBody DtoAsociacion dto) {
        return new ResponseEntity<>(asociacionService.crearAsoci(dto), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoAsociacionResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody DtoAsociacion dto) {
        return ResponseEntity.ok(asociacionService.actualizarAsoci(id, dto));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoAsociacionResponse> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody DTOCambioEstado dto) {
        return ResponseEntity.ok(asociacionService.cambiarEstado(id, dto));
    }
}

