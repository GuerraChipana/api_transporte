package com.example.transporte.vehicular.api_transporte.ms_transporte.controllers;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona.BuscarPersonaDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona.PersonaDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona.PersonaResponseDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.services.PersonaService;
import com.example.transporte.vehicular.api_transporte.security.UserDetailsImpl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/personas")
@RequiredArgsConstructor
public class PersonaController {

    private final PersonaService personaService;

    // 1. CONSULTAR RENIEC
    @PostMapping("/reniec")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<Map<String, Object>> consultarReniec(
            @RequestBody BuscarPersonaDto dto,
            @AuthenticationPrincipal UserDetailsImpl userAuth) {

        return ResponseEntity.ok(personaService.consultarPersona(dto, userAuth.getId()));
    }

    // 2. CREAR PERSONA
    @PostMapping
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<PersonaResponseDto> crear(@RequestBody @jakarta.validation.Valid PersonaDto dto) {
        return new ResponseEntity<>(personaService.crearPersona(dto), HttpStatus.CREATED);
    }

    // 3. LISTAR TODAS
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<PersonaResponseDto>> listar() {
        return ResponseEntity.ok(personaService.listarPersonas());
    }

    // 4. ACTUALIZAR
    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<PersonaResponseDto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PersonaDto dto) {
        return ResponseEntity.ok(personaService.actualizarPersona(id, dto));
    }

    // 5. BUSCAR POR ID
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PersonaResponseDto> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(personaService.obtenerPersonaPorId(id));
    }

    // 6. CAMBIAR ESTADO
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<PersonaResponseDto> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody DTOCambioEstado dto) {
        return ResponseEntity.ok(personaService.cambiarEstado(id, dto));
    }
}