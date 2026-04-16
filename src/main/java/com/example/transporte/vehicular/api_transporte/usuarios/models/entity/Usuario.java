package com.example.transporte.vehicular.api_transporte.usuarios.models.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.*;

@Entity
@Table(name = "user_sistemas", uniqueConstraints = {
        @UniqueConstraint(columnNames = "dni"),
        @UniqueConstraint(columnNames = "correo"),
        @UniqueConstraint(columnNames = "usuario"),
        @UniqueConstraint(columnNames = "google_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_user;

    @Column(length = 8, nullable = false)
    private String dni;

    @Column(length = 100, nullable = false)
    private String nombre;

    @Column(length = 100, nullable = false)
    private String ap_paterno;

    @Column(length = 100, nullable = false)
    private String ap_materno;

    @Column(length = 120, nullable = false)
    private String correo;

    @Column(length = 50, nullable = false)
    private String usuario;

    @Column(length = 255, nullable = true)
    private String contrasena;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RolUsuario rol;

    @Column(columnDefinition = "TINYINT DEFAULT 1")
    private Integer estado = 1;

    @Column(length = 400)
    private String detalle_baja;

    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private LocalDateTime fecha_creacion;

    @Column(name = "fecha_actualizacion", insertable = false, updatable = false)
    private LocalDateTime fecha_actualizacion;

    // ─── OAuth2 ───────────────────────────────────────────────
    // 'local' → se registró manualmente con usuario/contraseña
    // 'google' → solo usa Google para iniciar sesión
    // 'ambos' → tenía cuenta local y luego vinculó Google
    @Column(length = 10, nullable = false)
    private String provider = "local";

    // ID único que Google asigna al usuario (claim "sub" del token de Google)
    @Column(name = "google_id", length = 255)
    private String googleId;

    // true cuando Google confirma que el correo es válido,
    // o cuando implementemos verificación por correo en registro manual
    @Column(name = "email_verificado")
    private Boolean emailVerificado = false;

    // ─── 2FA ──────────────────────────────────────────────────
    // Secret TOTP generado con la app (Google Authenticator, etc.)
    // Solo se rellena cuando el usuario activa el 2FA tipo TOTP
    @Column(name = "totp_secret", length = 255)
    private String totpSecret;

    // 'ninguno' → 2FA desactivado
    // 'totp' → usa app autenticadora (Google Authenticator, Authy…)
    // 'email' → recibe código por correo
    @Column(name = "two_factor_method", length = 10)
    private String twoFactorMethod = "ninguno";
}