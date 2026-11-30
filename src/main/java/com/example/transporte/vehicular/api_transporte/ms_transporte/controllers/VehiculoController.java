package com.example.transporte.vehicular.api_transporte.ms_transporte.controllers;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.comunes.PaginaResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiculo.VehiculoDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiculo.VehiculoResponseDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.services.VehiculoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.apache.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/vehiculos")
@RequiredArgsConstructor
public class VehiculoController {

    private final VehiculoService vehiculoService;

    // CREAR VEHÍCULO (Con imagen opcional)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<VehiculoResponseDto> crear(
            @ModelAttribute VehiculoDto dto,
            @RequestParam(value = "imagen", required = false) MultipartFile file) {
        return ResponseEntity
                .status(HttpStatus.SC_CREATED)
                .body(vehiculoService.crearVehiculo(dto, file));
    }

    // 2. LISTAR TODOS CON PAGINACIÓN
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaginaResponse<VehiculoResponseDto>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamano) {
        return ResponseEntity.ok(vehiculoService.listarVehiculos(pagina, tamano));
    }

    // 3. LISTAR SOLO VEHÍCULOS ACTIVOS CON PAGINACIÓN
    @GetMapping("/activos")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaginaResponse<VehiculoResponseDto>> listarActivos(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamano) {
        return ResponseEntity.ok(vehiculoService.listarActivosConPaginacion(pagina, tamano));
    }

    // 4. BUSCAR VEHÍCULOS POR TÉRMINO (placa, marca)
    @GetMapping("/buscar")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaginaResponse<VehiculoResponseDto>> buscar(
            @RequestParam String termino,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamano) {
        return ResponseEntity.ok(vehiculoService.buscarVehiculos(termino, pagina, tamano));
    }

    // 5. LISTAR POR ESTADO
    @GetMapping("/estado/{estado}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PaginaResponse<VehiculoResponseDto>> listarPorEstado(
            @PathVariable Integer estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamano) {
        return ResponseEntity.ok(vehiculoService.listarPorEstado(estado, pagina, tamano));
    }

    // 6. OBTENER POR ID
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()") // Cualquier usuario logueado puede ver el detalle
    public ResponseEntity<VehiculoResponseDto> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(vehiculoService.obtenerPorId(id));
    }

    // 7. ACTUALIZAR VEHÍCULO
    @PatchMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<VehiculoResponseDto> actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute VehiculoDto dto, // Recibe campos sueltos (placa, color...)
            @RequestParam(value = "imagen", required = false) MultipartFile file // Imagen opcional
    ) {
        return ResponseEntity.ok(vehiculoService.actualizarVehiculo(id, dto, file));
    }

    // 8. CAMBIO DE ESTADO
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<VehiculoResponseDto> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody DTOCambioEstado dto) {
        return ResponseEntity.ok(vehiculoService.cambiarEstado(id, dto));
    }

}