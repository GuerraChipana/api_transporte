package com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
// import java.time.LocalDateTime;

@Entity
@Table(name = "tuc")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Tuc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_tuc;

    private Integer n_tuc;
    private Integer ano_tuc;

    @ManyToOne
    @JoinColumn(name = "id_asociacion")
    private Asociacion asociacion;

    @ManyToOne
    @JoinColumn(name = "id_vehiculo", nullable = false)
    private Vehiculo vehiculo;

    @Column(nullable = false)
    private LocalDate fecha_desde;

    @Column(nullable = false)
    private LocalDate fecha_hasta;

    // Usamos el Enum y el Converter que creamos antes
    // OJO: No le ponemos 'nullable = false' en el código Java si queremos que al
    // principio sea null
    // para que el método automático lo llene. Pero para la BD sí es obligatorio.
    @Column(length = 20)
    private EstadoVigencia estado_vigencia;

    @Column(columnDefinition = "TINYINT DEFAULT 1")
    private Integer estado = 1;

    private String detalle_baja;

    // @Column(name = "fecha_creacion", insertable = false, updatable = false)
    // private LocalDateTime fechaCreacion;

    // =================================================================
    // LÓGICA AUTOMÁTICA (LA MAGIA)
    // =================================================================

    // Se ejecuta antes de CREAR (Insert)
    @PrePersist
    public void alCrear() {
        calcularVigencia();
    }

    // Se ejecuta antes de ACTUALIZAR (Update)
    @PreUpdate
    public void alActualizar() {
        calcularVigencia();
    }

    private void calcularVigencia() {
        if (this.fecha_hasta == null) {
            return; // O lanzar error si es obligatorio
        }

        LocalDate hoy = LocalDate.now();

        // Si la fecha de fin es anterior a hoy (ayer, hace un mes, etc) -> VENCIDO
        if (this.fecha_hasta.isBefore(hoy)) {
            this.estado_vigencia = EstadoVigencia.VENCIDO;
        } else {
            // Si es hoy o futuro -> NO VENCIDO
            this.estado_vigencia = EstadoVigencia.NO_VENCIDO;
        }
    }
}