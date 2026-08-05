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
        @UniqueConstraint(columnNames = "usuario")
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

 // 1. Quítale el "nullable = false" si lo tenía, porque los de Google no tendrán clave
    @Column(length = 255)
    private String contrasena;

    // 2. Agrega los nuevos campos para Google
    @Column(name = "foto_url", length = 500)
    private String fotoUrl;

    @Column(name = "proveedor_auth", length = 10)
    private String proveedorAuth = "LOCAL";

    @Column(name = "google_id", length = 255, unique = true)
    private String googleId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RolUsuario rol;

    @Column(columnDefinition = "TINYINT DEFAULT 1")
    private Integer estado = 1;

    @Column(length = 400)
    private String detalle_baja;

    // Manejo automático de fechas por Hibernate
    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private LocalDateTime fecha_creacion;

    @Column(name = "fecha_actualizacion", insertable = false, updatable = false)
    private LocalDateTime fecha_actualizacion;

    // Campos 2FA, todavia no se usara
    private String two_factor_secret;
    private Boolean is_two_factor_enabled = false;
    
}
