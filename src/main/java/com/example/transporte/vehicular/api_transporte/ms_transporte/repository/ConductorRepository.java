package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Conductor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConductorRepository extends JpaRepository<Conductor, Long> {

    // Validar duplicado de licencia
    // Spring busca la variable "numLicencia" en tu entidad
    Optional<Conductor> findByNumLicencia(String numLicencia);

    // Verificar si una persona ya es conductor
    boolean existsByPersona_IdPers(Long idPersona);

    // Para el update: valida si existe licencia en otro ID diferente al mío
    boolean existsByNumLicenciaAndIdConducNot(String numLicencia, Long idConduc);

    // Si tu estado es Integer (1=Activo, 0=Inactivo)
    long countByEstado(Integer estado);
}