package com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity;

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
@Table(name = "empadronamientos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Empadronamiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_empa")
    private Long idEmpa;

    @Column(name = "n_empadronamiento", nullable = false, unique = true)
    private String nEmpadronamiento;

    @ManyToOne
    @JoinColumn(name = "id_vehiculo")
    private Vehiculo vehiculo;

    @ManyToOne
    @JoinColumn(name = "id_asociacion")
    private Asociacion asociacion;

    @Column(columnDefinition = "TINYINT DEFAULT 1")
    private Integer estado = 1;

    private String detalle_baja;
}