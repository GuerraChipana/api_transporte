package com.example.transporte.vehicular.api_transporte.ms_transporte.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiSeguros.DtoVehiSeguResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiSeguros.DtoVehiSeguResquest;
import com.example.transporte.vehicular.api_transporte.ms_transporte.services.VehiculoSeguroService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/vehiculos-seguros")
public class VehiculoSeguroController {

    private final VehiculoSeguroService vehiculoSeguroService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<DtoVehiSeguResponse>> listar() {
        return ResponseEntity.ok(vehiculoSeguroService.listar());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DtoVehiSeguResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(vehiculoSeguroService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoVehiSeguResponse> crear(@RequestBody DtoVehiSeguResquest dto) {
        return new ResponseEntity<>(vehiculoSeguroService.crearVehiSeguro(dto), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoVehiSeguResponse> actualizar(
            @PathVariable Long id,
            @RequestBody DtoVehiSeguResquest dto) {
        return ResponseEntity.ok(vehiculoSeguroService.actualizarVehiSeguro(id, dto));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoVehiSeguResponse> cambiarEstado(
            @PathVariable Long id,
            @RequestBody DTOCambioEstado dto) {
        return ResponseEntity.ok(vehiculoSeguroService.cambiarEstado(id, dto));
    }
}
