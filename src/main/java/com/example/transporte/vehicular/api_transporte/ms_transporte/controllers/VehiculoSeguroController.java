package com.example.transporte.vehicular.api_transporte.ms_transporte.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.comunes.PaginaResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiSeguros.DtoVehiSeguResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiSeguros.DtoVehiSeguResquest;
import com.example.transporte.vehicular.api_transporte.ms_transporte.services.VehiculoSeguroService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/vehiculos-seguros")
public class VehiculoSeguroController {

    private final VehiculoSeguroService vehiculoSeguroService;

    // --- ENDPOINTS PAGINADOS ---

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaginaResponse<DtoVehiSeguResponse>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamano) {
        return ResponseEntity.ok(vehiculoSeguroService.listarSegurosPaginados(pagina, tamano));
    }

    @GetMapping("/activos")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaginaResponse<DtoVehiSeguResponse>> listarActivos(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamano) {
        return ResponseEntity.ok(vehiculoSeguroService.listarActivosPaginados(pagina, tamano));
    }

    @GetMapping("/buscar")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaginaResponse<DtoVehiSeguResponse>> buscar(
            @RequestParam String termino,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamano) {
        return ResponseEntity.ok(vehiculoSeguroService.buscarSegurosPaginados(termino, pagina, tamano));
    }

    @GetMapping("/estado/{estado}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaginaResponse<DtoVehiSeguResponse>> listarPorEstado(
            @PathVariable Integer estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamano) {
        return ResponseEntity.ok(vehiculoSeguroService.listarPorEstadoPaginados(estado, pagina, tamano));
    }

    // --- ENDPOINTS CLÁSICOS ---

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
            @Valid @RequestBody DtoVehiSeguResquest dto) {
        return ResponseEntity.ok(vehiculoSeguroService.actualizarVehiSeguro(id, dto));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<DtoVehiSeguResponse> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody DTOCambioEstado dto) {
        return ResponseEntity.ok(vehiculoSeguroService.cambiarEstado(id, dto));
    }
}