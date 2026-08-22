package com.example.transporte.vehicular.api_transporte.ms_transporte.controllers;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.conductor.DtoConductorRequest;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.conductor.DtoConductorResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.services.ConductorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conductores")
@RequiredArgsConstructor
public class ConductorController {

    private final ConductorService conductorService;

    // 1. LISTAR
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<DtoConductorResponse>> listar() {
        return ResponseEntity.ok(conductorService.listar());
    }

    // 2. OBTENER POR ID
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DtoConductorResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(conductorService.obtenerPorId(id));
    }

    // 3. CREAR (Crea conductor y asigna vehículos si se envían)
    @PostMapping
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoConductorResponse> crear(@Valid @RequestBody DtoConductorRequest dto) {
        return new ResponseEntity<>(conductorService.crear(dto), HttpStatus.CREATED);
    }

    // 4. ACTUALIZAR (Actualiza datos y reemplaza la lista de vehículos)
    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoConductorResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody DtoConductorRequest dto) {
        return ResponseEntity.ok(conductorService.actualizar(id, dto));
    }

    // 5. CAMBIAR ESTADO
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoConductorResponse> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody DTOCambioEstado dto) {
        return ResponseEntity.ok(conductorService.cambiarEstado(id, dto));
    }
}

