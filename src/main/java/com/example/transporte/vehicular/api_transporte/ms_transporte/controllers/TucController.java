package com.example.transporte.vehicular.api_transporte.ms_transporte.controllers;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.tuc.DtoTucRequest;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.tuc.DtoTucResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.services.TucService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tucs")
@RequiredArgsConstructor
public class TucController {

    private final TucService tucServi;

    // 1. LISTAR TODOS
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<DtoTucResponse>> listar() {
        return ResponseEntity.ok(tucServi.listar());
    }

    // 2. OBTENER POR ID
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DtoTucResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(tucServi.obtenerPorId(id));
    }

    // 3. CREAR TUC
    @PostMapping
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoTucResponse> crear(@RequestBody DtoTucRequest dto) {
        return new ResponseEntity<>(tucServi.crearTuc(dto), HttpStatus.CREATED);
    }

    // 4. ACTUALIZAR TUC
    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoTucResponse> actualizar(
            @PathVariable Long id,
            @RequestBody DtoTucRequest dto) {
        return ResponseEntity.ok(tucServi.actualizarTuc(id, dto));
    }

    // 5. CAMBIAR ESTADO (Baja lógica)
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoTucResponse> cambiarEstado(
            @PathVariable Long id,
            @RequestBody DTOCambioEstado dto) {
        return ResponseEntity.ok(tucServi.cambiarEstado(id, dto));
    }
}