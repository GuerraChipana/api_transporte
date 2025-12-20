package com.example.transporte.vehicular.api_transporte.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.transporte.vehicular.api_transporte.usuarios.auth.security.AuthTokenFilter;

@Configuration
@EnableMethodSecurity // IMPORTANTE: Esto permite usar @PreAuthorize en los Controllers
@RequiredArgsConstructor
public class SecurityConfig {

    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter() {
        return new AuthTokenFilter();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // 1. ZONA PÚBLICA (Cualquiera entra sin token)
                        // Login y Registro siempre deben ser públicos
                        .requestMatchers("/api/auth/**").permitAll()

                        // Si sirvieras imágenes estáticas desde Spring (opcional)
                        // .requestMatchers("/images/**").permitAll()

                        // 2. ZONA PRIVADA (Todo lo demás requiere Token)
                        // Al usar anyRequest().authenticated(), automáticamente proteges:
                        // - /api/usuarios/**
                        // - /api/personas/**
                        // - /api/vehiculos/** (cuando lo crees)
                        // - /api/conductores/** (cuando lo crees)
                        // SIN NECESIDAD DE AGREGARLOS AQUÍ.
                        .anyRequest().authenticated());

        http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}