package com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity;

import java.time.LocalDate;
// import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "vehiculo_seguros")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VehiculoSeguro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_vehseg;

    @ManyToOne
    @JoinColumn(name = "id_aseguradora", nullable = false)
    private Aseguradora aseguradora;

    @ManyToOne
    @JoinColumn(name = "id_vehiculo", nullable = false)
    private Vehiculo vehiculo;

    @Column(name = "n_poliza", length = 25)
    private String nPoliza;

    private LocalDate fecha_vigencia_desde;
    private LocalDate fecha_vigencia_hasta;

    @Column(length = 20)
    private String estado_vencimiento;

    @Column(columnDefinition = "TINYINT DEFAULT 1")
    private Integer estado = 1;

    private String detalle_baja;

    // @Column(name = "fecha_creacion", insertable = false, updatable = false)
    // private LocalDateTime fechaCreacion;
}