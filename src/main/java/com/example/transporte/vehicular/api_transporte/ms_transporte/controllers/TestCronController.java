package com.example.transporte.vehicular.api_transporte.ms_transporte.controllers;

import com.example.transporte.vehicular.api_transporte.ms_transporte.services.CronJobService;
import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("dev") // Este controlador solo estará activo en el perfil de desarrollo
@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestCronController {

    private final CronJobService cronJobService;

    // Endpoint manual para probar el Cron Job sin esperar a medianoche
    // POST: http://localhost:8080/api/test/forzar-vencimientos
    @PostMapping("/forzar-vencimientos")
    @PreAuthorize("hasRole('superadministrador')") // Solo el jefe puede forzar esto
    public ResponseEntity<String> forzarBarrido() {

        cronJobService.barridoDiarioDeVencimientosTuc();
        cronJobService.barridoDiarioDeVencimientosSeguros();

        return ResponseEntity.ok("Proceso de verificación de vencimientos ejecutado manualmente.");
    }
}