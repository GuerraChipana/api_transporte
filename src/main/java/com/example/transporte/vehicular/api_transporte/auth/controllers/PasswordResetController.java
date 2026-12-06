package com.example.transporte.vehicular.api_transporte.auth.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.transporte.vehicular.api_transporte.auth.password.PasswordResetService;
import com.example.transporte.vehicular.api_transporte.auth.password.RestablecerPasswordRequest;
import com.example.transporte.vehicular.api_transporte.auth.password.SolicitarCodigoRequest;

// /api/auth/** ya es público en SecurityConfig.
@RestController
@RequestMapping("/api/auth/password")
@RequiredArgsConstructor
public class PasswordResetController {

    private final PasswordResetService service;

    @PostMapping("/solicitar")
    public ResponseEntity<Void> solicitar(@Valid @RequestBody SolicitarCodigoRequest request) {
        service.solicitarCodigo(request.getCorreo().trim());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/restablecer")
    public ResponseEntity<Void> restablecer(@Valid @RequestBody RestablecerPasswordRequest request) {
        service.restablecer(request);
        return ResponseEntity.noContent().build();
    }
}