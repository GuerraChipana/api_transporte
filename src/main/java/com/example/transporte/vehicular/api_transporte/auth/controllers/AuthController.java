package com.example.transporte.vehicular.api_transporte.auth.controllers;

import com.example.transporte.vehicular.api_transporte.auth.dto.GoogleLoginRequest;
import com.example.transporte.vehicular.api_transporte.auth.dto.JwtResponse;
import com.example.transporte.vehicular.api_transporte.auth.dto.LoginRequest;
import com.example.transporte.vehicular.api_transporte.auth.dto.RefreshTokenRequest;
import com.example.transporte.vehicular.api_transporte.auth.dto.ValidarLogin2FARequest;
import com.example.transporte.vehicular.api_transporte.auth.services.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> authenticateUser(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return ResponseEntity.ok(authService.loginClasico(request, httpRequest));
    }

    @PostMapping("/2fa/validar-login")
    public ResponseEntity<JwtResponse> validarLogin2FA(@Valid @RequestBody ValidarLogin2FARequest request, HttpServletRequest httpRequest) {
        return ResponseEntity.ok(authService.validarLogin2FA(request, httpRequest));
    }

    @PostMapping("/google")
    public ResponseEntity<JwtResponse> authenticateWithGoogle(@RequestBody GoogleLoginRequest request, HttpServletRequest httpRequest) {
        return ResponseEntity.ok(authService.loginConGoogle(request.getToken(), httpRequest));
    }

    @PostMapping("/refresh")
    public ResponseEntity<JwtResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.renovarTokens(request.getRefreshToken()));
    }
}