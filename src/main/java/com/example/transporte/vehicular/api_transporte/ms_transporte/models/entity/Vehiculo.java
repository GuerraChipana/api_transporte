package com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity;

// import java.time.LocalDateTime;
import java.time.Year;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "vehiculos")
public class Vehiculo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_vehi")
    private Long idVehi;

    @Column(length = 200)
    private String imagen_url;

    @Column(nullable = false, length = 15, unique = true)
    private String placa;

    @Column(name = "n_tarjeta", nullable = false, length = 20, unique = true)
    private String nTarjeta;

    @Column(name = "n_motor", nullable = false, length = 20, unique = true)
    private String nMotor;

    @Column(nullable = false, length = 50)
    private String marca;

    @Column(nullable = false, length = 20)
    private String color;

    @Column(nullable = false)
    private Year ano_de_compra; // Java tiene clase Year

    // PROPIETARIO 1 (Obligatorio)
    @ManyToOne
    @JoinColumn(name = "propietario_1_id", nullable = false)
    private Persona propietario1;

    // PROPIETARIO 2 (Opcional)
    @ManyToOne
    @JoinColumn(name = "propietario_2_id")
    private Persona propietario2;

    @Column(columnDefinition = "TINYINT DEFAULT 1")
    private Integer estado;

    private String detalle_baja;

    // @Column(name = "fecha_creacion", insertable = false, updatable = false)
    // private LocalDateTime fecha_creacion;

    // @Column(name = "fecha_actualizacion", insertable = false, updatable = false)
    // private LocalDateTime fecha_actualizacion;

    @ManyToMany
    @JoinTable(name = "conductor_vehiculo", joinColumns = @JoinColumn(name = "id_vehiculo"), inverseJoinColumns = @JoinColumn(name = "id_conductor"))
    private Set<Conductor> conductores = new HashSet<>();
}
