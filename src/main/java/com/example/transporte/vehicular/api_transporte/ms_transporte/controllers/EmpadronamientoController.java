package com.example.transporte.vehicular.api_transporte.ms_transporte.controllers;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.empadronamiento.DtoEmpadronamientoRequest;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.empadronamiento.DtoEmpadronamientoResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.services.EmpadronamientoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/empadronamientos")
@RequiredArgsConstructor
public class EmpadronamientoController {

    private final EmpadronamientoService empadronamientoService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<DtoEmpadronamientoResponse>> listar() {
        return ResponseEntity.ok(empadronamientoService.listar());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DtoEmpadronamientoResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(empadronamientoService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoEmpadronamientoResponse> crear(@RequestBody DtoEmpadronamientoRequest dto) {
        return new ResponseEntity<>(empadronamientoService.crearEmpad(dto), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoEmpadronamientoResponse> actualizar(
            @PathVariable Long id,
            @RequestBody DtoEmpadronamientoRequest dto) {
        return ResponseEntity.ok(empadronamientoService.actualizarEmpad(id, dto));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoEmpadronamientoResponse> cambiarEstado(
            @PathVariable Long id,
            @RequestBody DTOCambioEstado dto) {
        return ResponseEntity.ok(empadronamientoService.cambiarEstado(id, dto));
    }
}