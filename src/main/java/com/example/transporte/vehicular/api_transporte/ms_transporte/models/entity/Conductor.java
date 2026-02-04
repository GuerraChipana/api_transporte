package com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "conductores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Conductor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_conduc")
    private Long idConduc;

    // RELACIÓN: Un conductor ES una persona
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_persona", nullable = false)
    private Persona persona;

    @Column(name = "n_licencia", nullable = false, unique = true)
    private String numLicencia;

    @Column(nullable = false)
    private LocalDate fecha_desde;

    @Column(nullable = false)
    private LocalDate fecha_hasta;

    @Column(length = 20, columnDefinition = "VARCHAR(20) DEFAULT 'B'")
    private String clase;

    @Column(nullable = false, length = 20)
    private String categoria;

    @Column(length = 50)
    private String restriccion;

    @Column(nullable = false, length = 10, name = "g_sangre")
    private String grupSangre;

    @Column(columnDefinition = "TINYINT DEFAULT 1")
    private Integer estado = 1;

    private String detalle_baja;

    // RELACIÓN MANY-TO-MANY CON VEHÍCULOS
    // "mappedBy" significa que la configuración fuerte está en la clase Vehiculo
    @ManyToMany(mappedBy = "conductores")
    @JsonIgnore // Evita que al pedir un conductor, te traiga todos sus vehiculos y se haga un
                // bucle infinito
    private Set<Vehiculo> vehiculos = new HashSet<>();
}