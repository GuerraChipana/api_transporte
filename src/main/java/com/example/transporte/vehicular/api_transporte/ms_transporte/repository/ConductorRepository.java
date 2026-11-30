package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Conductor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface ConductorRepository extends JpaRepository<Conductor, Long> {

    Optional<Conductor> findByNumLicencia(String numLicencia);

    boolean existsByPersona_IdPers(Long idPersona);

    boolean existsByNumLicenciaAndIdConducNot(String numLicencia, Long idConduc);

    long countByEstado(Integer estado);

    @Query("SELECT COUNT(c) FROM Conductor c WHERE c.estado = :estado AND c.fecha_hasta >= :hoy")
    long contarLicenciasVigentes(@Param("estado") Integer estado, @Param("hoy") LocalDate hoy);

    @Query("SELECT COUNT(c) FROM Conductor c WHERE c.estado = :estado AND c.fecha_hasta < :hoy")
    long contarLicenciasVencidas(@Param("estado") Integer estado, @Param("hoy") LocalDate hoy);
}
