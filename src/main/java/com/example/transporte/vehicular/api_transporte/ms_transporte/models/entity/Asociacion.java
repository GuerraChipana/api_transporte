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
@Table(name = "asociaciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Asociacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asoci")
    private Long idAsoci;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 200)
    private String documento;
    
    @Column(columnDefinition = "TINYINT DEFAULT 1")
    private Integer estado = 1;
   
    @Column(length = 400)
    private String detalle_baja;

    // @Column(name = "fecha_creacion", insertable = false, updatable = false)
    // private LocalDateTime fechaCreacion;

    // @Column(name = "fecha_actualizacion", insertable = false, updatable = false)
    // private LocalDateTime fechaActualizacion;

}