package com.example.transporte.vehicular.api_transporte.ms_transporte.controllers;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.aseguradora.DtoAseguradaResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.aseguradora.DtoAseguradora;
import com.example.transporte.vehicular.api_transporte.ms_transporte.services.AseguradoraService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aseguradoras")
@RequiredArgsConstructor
public class AseguradoraController {

    private final AseguradoraService aseguradoraService;

    // 1. LISTAR TODAS
    @GetMapping
    @PreAuthorize("isAuthenticated()") // Cualquier usuario logueado puede ver
    public ResponseEntity<List<DtoAseguradaResponse>> listar() {
        return ResponseEntity.ok(aseguradoraService.listar());
    }

    // 2. OBTENER POR ID
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DtoAseguradaResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(aseguradoraService.obtenerPorId(id));
    }

    // 3. CREAR ASEGURADORA
    @PostMapping
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoAseguradaResponse> crear(@Valid @RequestBody DtoAseguradora dto) {
        return new ResponseEntity<>(aseguradoraService.crearAseg(dto), HttpStatus.CREATED);
    }

    // 4. ACTUALIZAR ASEGURADORA
    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoAseguradaResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody DtoAseguradora dto) {
        return ResponseEntity.ok(aseguradoraService.actualizarAseg(id, dto));
    }

    // 5. CAMBIAR ESTADO (Soft Delete / Activación)
    // Usamos PATCH porque solo modificamos una parte del recurso (el estado)
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoAseguradaResponse> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody DTOCambioEstado dto) {
        return ResponseEntity.ok(aseguradoraService.cambiarEstado(id, dto));
    }
}

