package com.example.transporte.vehicular.api_transporte.sessions.controllers;

import com.example.transporte.vehicular.api_transporte.security.UserDetailsImpl;
import com.example.transporte.vehicular.api_transporte.security.jwt.JwtUtils;
import com.example.transporte.vehicular.api_transporte.sessions.services.UserSessionService;
import com.example.transporte.vehicular.api_transporte.sessions.dto.UserSessionResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/sesiones")
@RequiredArgsConstructor
public class UserSessionController {
    private final UserSessionService sessionService;
    private final JwtUtils jwtUtils;

    @GetMapping
    public ResponseEntity<List<UserSessionResponse>> listar(@AuthenticationPrincipal UserDetailsImpl user) {
        return ResponseEntity.ok(sessionService.list(user.getId()));
    }

    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> cerrar(@AuthenticationPrincipal UserDetailsImpl user,
                                       @PathVariable String sessionId) {
        sessionService.revoke(user.getId(), sessionId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/otras")
    public ResponseEntity<Void> cerrarOtras(@AuthenticationPrincipal UserDetailsImpl user,
                                            HttpServletRequest request) {
        String token = jwtUtils.resolveToken(request);
        sessionService.revokeOthers(user.getId(), jwtUtils.getSessionIdFromJwtToken(token));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/actual")
    public ResponseEntity<Void> cerrarActual(@AuthenticationPrincipal UserDetailsImpl user,
                                             HttpServletRequest request) {
        String token = jwtUtils.resolveToken(request);
        sessionService.revoke(user.getId(), jwtUtils.getSessionIdFromJwtToken(token));
        return ResponseEntity.noContent().build();
    }
}
