package com.example.transporte.vehicular.api_transporte.ms_transporte.controllers;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona.BuscarPersonaDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona.CambioEstadoPersonaDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona.PersonaDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Persona;
import com.example.transporte.vehicular.api_transporte.ms_transporte.services.PersonaService;
import com.example.transporte.vehicular.api_transporte.usuarios.controllers.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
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
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')") // solo roles de mayor rango
    // @PreAuthorize("isAuthenticated()") // Cualquier rol logueado puede consultar
    public ResponseEntity<Map<String, Object>> consultarReniec(
            @RequestBody BuscarPersonaDto dto,
            @AuthenticationPrincipal UserDetailsImpl userAuth) {

        return ResponseEntity.ok(personaService.consultarPersona(dto, userAuth.getId()));
    }

    // 2. CREAR PERSONA
    @PostMapping
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<Persona> crear(@RequestBody PersonaDto dto) {
        return ResponseEntity.ok(personaService.crearPersona(dto));
    }

    // 3. LISTAR TODAS
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Persona>> listar() {
        return ResponseEntity.ok(personaService.listarPersonas());
    }

    // 4. ACTUALIZAR
    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<Persona> actualizar(@PathVariable Long id, @RequestBody PersonaDto dto) {
        return ResponseEntity.ok(personaService.actualizarPersona(id, dto));
    }

    // 4. BUSCAR POR ID
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Persona> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(personaService.obtenerPersonaPorId(id));
    }

    // 5. CAMBIAR ESTADO
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<Persona> cambiarEstado(@PathVariable Long id, @RequestBody CambioEstadoPersonaDto dto) {
        return ResponseEntity.ok(personaService.cambiarEstado(id, dto));
    }
}