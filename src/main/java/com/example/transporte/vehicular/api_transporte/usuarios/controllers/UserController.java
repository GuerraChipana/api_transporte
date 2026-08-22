package com.example.transporte.vehicular.api_transporte.usuarios.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import com.example.transporte.vehicular.api_transporte.security.UserDetailsImpl;
import com.example.transporte.vehicular.api_transporte.usuarios.models.dtos.UserChangeCredentialRequest;
import com.example.transporte.vehicular.api_transporte.usuarios.models.dtos.UserChangeStatusRequest;
import com.example.transporte.vehicular.api_transporte.usuarios.models.dtos.UserCreateRequest;
import com.example.transporte.vehicular.api_transporte.usuarios.models.dtos.UserResponse;
import com.example.transporte.vehicular.api_transporte.usuarios.models.dtos.UserUpdateRequest;
import com.example.transporte.vehicular.api_transporte.usuarios.service.UsuarioService;

import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UserController {

    private final UsuarioService usuarioService;

    // 1. LISTAR: Solo Superadmin y Admin
    @GetMapping
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<List<UserResponse>> findAll() {
        return ResponseEntity.ok(usuarioService.listarUsuarios());
    }

    // 2. BUSCAR POR ID: Solo Superadmin y Admin
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    public ResponseEntity<UserResponse> find(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtenerPorId(id));
    }

    // 3. CREAR: Solo Superadmin
    @PostMapping
    @PreAuthorize("hasRole('superadministrador')")
    public ResponseEntity<UserResponse> create(@Valid @RequestBody UserCreateRequest dto) {
        UserResponse nuevo = usuarioService.crearUsuario(dto);
        return new ResponseEntity<>(nuevo, HttpStatus.CREATED);
    }

    // 4. CAMBIAR PROPIAS CREDENCIALES: Disponible para los 4 roles
    // Esto cubre a superadmin, admin, moderador y asistente.
    @PatchMapping("/cambio-credencial")
    @PreAuthorize("isAuthenticated()")
    public UserResponse cambiarCredenciales(
            @AuthenticationPrincipal UserDetailsImpl userAuth,
            @RequestBody UserChangeCredentialRequest request) {
        Long id = userAuth.getId();
        return usuarioService.cambiarCredenciales(id, request);
    }

    // 5. CAMBIAR ESTADO (Dar de baja): Solo Superadmin
    @PatchMapping("/cambiar-estado/{id}")
    @PreAuthorize("hasAnyRole('superadministrador')")
    public ResponseEntity<UserResponse> cambiarEstado(
            @PathVariable Long id,
            @RequestBody UserChangeStatusRequest dto) {
        UserResponse actualizado = usuarioService.cambiarEstado(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    // 6. ACTUALIZAR GENERAL: Solo Superadmin y Admin
    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('superadministrador')")
    public ResponseEntity<UserResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest dto) {
        UserResponse actualizado = usuarioService.actualizarUsuario(id, dto);
        return ResponseEntity.ok(actualizado);
    }
}   
