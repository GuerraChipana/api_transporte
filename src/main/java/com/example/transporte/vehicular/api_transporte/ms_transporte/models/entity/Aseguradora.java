package com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity;

// import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "aseguradoras")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Aseguradora {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_aseg")
    private Long idAseg;

    @Column(nullable = false, length = 50)
    private String aseguradora;

    @Column(columnDefinition = "TINYINT DEFAULT 1")
    private Integer estado = 1;

    @Column(length = 400)
    private String detalle_baja;

//     @Column(name = "fecha_creacion", insertable = false, updatable = false)
//     private LocalDateTime fechaCreacion;

//     @Column(name = "fecha_actualizacion", insertable = false, updatable = false)
//     private LocalDateTime fechaActualizacion;
}