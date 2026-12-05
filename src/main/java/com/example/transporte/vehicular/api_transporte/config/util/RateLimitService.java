package com.example.transporte.vehicular.api_transporte.config.util;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import java.time.Duration;

// Freno simple contra fuerza bruta sobre los 6 dígitos del TOTP (login, activar, desactivar, regenerar).
// Reutiliza Caffeine, que ya está en el pom para el cache del dashboard.
@Component
public class RateLimitService {

    private final Cache<String, Integer> intentos;
    private final int maxIntentos;

    public RateLimitService(
            @Value("${app.totp.rate-limit.max-attempts:5}") int maxIntentos,
            @Value("${app.totp.rate-limit.window-minutes:5}") long ventanaMinutos) {
        this.maxIntentos = maxIntentos;
        this.intentos = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(ventanaMinutos))
            .maximumSize(10_000)
            .build();
    }

    public void validarIntento(String clave) {
        Integer actual = intentos.getIfPresent(clave);
        int valor = actual == null ? 0 : actual;
        if (valor >= maxIntentos) {
            throw new NegocioException(
                "Demasiados intentos. Espera unos minutos antes de volver a intentarlo.",
                HttpStatus.TOO_MANY_REQUESTS);
        }
        intentos.put(clave, valor + 1);
    }

    public void limpiar(String clave) {
        intentos.invalidate(clave);
    }
}