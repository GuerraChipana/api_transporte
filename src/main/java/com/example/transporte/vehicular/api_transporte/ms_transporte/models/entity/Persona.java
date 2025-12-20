package com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity;

// import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "personas", uniqueConstraints = {
        @UniqueConstraint(columnNames = "dni"),
        @UniqueConstraint(columnNames = "correo")
})

public class Persona {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_pers;

    @Column(length = 8, nullable = false)
    private String dni;

    @Column(length = 100, nullable = false)
    private String nombre;

    @Column(length = 100, nullable = false)
    private String ap_paterno;

    @Column(length = 100)
    private String ap_materno;

    @Column(length = 11)
    private String telefono;

    @Column(length = 150)
    private String ubigeo;

    @Column(length = 100, nullable = false)
    private String correo;

    @Column(length = 250)
    private String domicilio;

    @Column(columnDefinition = "TEXT")
    private String foto;

    @Column(columnDefinition = "TINYINT DEFAULT 1")
    private Integer estado = 1;

    @Column(length = 400)
    private String detalle_baja;

    // @Column(name = "fecha_creacion", insertable = false, updatable = false)
    // private LocalDateTime fecha_creacion;

    // @Column(name = "fecha_actualizacion", insertable = false, updatable = false)
    // private LocalDateTime fecha_actualizacion;

}
