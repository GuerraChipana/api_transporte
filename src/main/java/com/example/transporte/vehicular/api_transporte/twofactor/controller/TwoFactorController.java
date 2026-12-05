package com.example.transporte.vehicular.api_transporte.twofactor.controller;

import com.example.transporte.vehicular.api_transporte.security.UserDetailsImpl;
import com.example.transporte.vehicular.api_transporte.twofactor.dto.*;
import com.example.transporte.vehicular.api_transporte.twofactor.service.TwoFactorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Todo aquí requiere sesión activa: el usuario gestiona su PROPIO 2FA.
@RestController
@RequestMapping("/api/usuarios/2fa")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class TwoFactorController {

    private final TwoFactorService twoFactorService;

    @GetMapping("/estado")
    public ResponseEntity<TwoFactorStatusResponse> estado(@AuthenticationPrincipal UserDetailsImpl user) {
        return ResponseEntity.ok(twoFactorService.obtenerEstado(user.getId()));
    }

    @PostMapping("/setup")
    public ResponseEntity<Setup2FAResponse> setup(@AuthenticationPrincipal UserDetailsImpl user) {
        return ResponseEntity.ok(twoFactorService.iniciarConfiguracion(user.getId()));
    }

    @PostMapping("/activar")
    public ResponseEntity<BackupCodesResponse> activar(
            @AuthenticationPrincipal UserDetailsImpl user,
            @Valid @RequestBody Verify2FARequest request) {
        List<String> codigos = twoFactorService.activar(user.getId(), request.getCodigo());
        return ResponseEntity.ok(new BackupCodesResponse(codigos));
    }

    @PostMapping("/desactivar")
    public ResponseEntity<Void> desactivar(
            @AuthenticationPrincipal UserDetailsImpl user,
            @RequestBody Disable2FARequest request) {
        twoFactorService.desactivar(user.getId(), request.getPassword(), request.getCodigo());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/regenerar-codigos")
    public ResponseEntity<BackupCodesResponse> regenerarCodigos(
            @AuthenticationPrincipal UserDetailsImpl user,
            @Valid @RequestBody Verify2FARequest request) {
        List<String> codigos = twoFactorService.regenerarCodigosRespaldo(user.getId(), request.getCodigo());
        return ResponseEntity.ok(new BackupCodesResponse(codigos));
    }
}